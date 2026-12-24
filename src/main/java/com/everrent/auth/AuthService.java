package com.everrent.auth;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mail.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AuthService {
    static class Problem extends RuntimeException {
        private static final long serialVersionUID = 1L;
        final int status;
        Problem(int status, String text) { super(text); this.status=status; }
    }
    private final AuthRepository repo;
    private final PasswordEncoder encoder;
    private final MailSender mail;
    private final SecureRandom random = new SecureRandom();
    private final Map<Long,Integer> attempts = new java.util.concurrent.ConcurrentHashMap<>();

    AuthService(AuthRepository repo, PasswordEncoder encoder, MailSender mail) {
        this.repo=repo;
        this.encoder=encoder;
        this.mail=mail;
    }

    static String normalize(String email) { return email.strip().toLowerCase(Locale.ROOT); }

    @Transactional
    public void register(AuthController.Signup input) {
        String email = normalize(input.email());
        if (input.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new Problem(400,"비밀번호는 UTF-8 기준 72바이트까지 입력하세요.");
        long id;
        try {
            id = repo.insert(email,encoder.encode(input.password()),input.nickname().strip(),
                input.phone()==null ? "" : input.phone().strip());
        } catch (DuplicateKeyException ex) {
            throw new Problem(409,"이미 등록된 이메일입니다. 인증 대기 중이면 이메일 인증을 진행하세요.");
        }
        send(id,email);
    }

    private AuthRepository.Account pending(String email) {
        return repo.find(normalize(email),true)
            .filter(a -> a.status().equals("PENDING_VERIFICATION") && a.hash()!=null)
            .orElseThrow(() -> new Problem(400,"인증 대기 중인 이메일을 확인하세요."));
    }

    @Transactional
    public void resend(String email) {
        var user = pending(email);
        if (repo.cooling(user.id())) throw new Problem(429,"마지막 발송 후 60초가 지나면 다시 요청하세요.");
        send(user.id(),user.email());
        attempts.remove(user.id());
    }

    private void send(long id, String email) {
        String code = String.format(Locale.ROOT,"%06d",random.nextInt(1_000_000));
        repo.issue(id,email,encoder.encode(code));
        var msg = new SimpleMailMessage();
        msg.setFrom("noreply@everrent.test");
        msg.setTo(email);
        msg.setSubject("[Everrent] 가입 이메일 인증");
        msg.setText("인증번호는 " + code + " 입니다. 10분 안에 입력해 주세요.");
        try { mail.send(msg); }
        catch (MailException e) { throw new Problem(503,"메일을 보내지 못했습니다. Mailpit 실행 상태를 확인하세요."); }
    }

    @Transactional
    public void verify(String email,String code) {
        long id = pending(email).id();
        var hash = repo.latest(id).orElseThrow(() -> new Problem(400,"인증번호가 만료되었습니다. 재전송을 요청하세요."));
        if (attempts.getOrDefault(id,0)>=5)
            throw new Problem(429,"입력 횟수를 초과했습니다. 새 인증번호를 요청하세요.");
        if (!encoder.matches(code,hash)) {
            attempts.merge(id,1,Integer::sum);
            throw new Problem(400,"인증번호가 일치하지 않습니다.");
        }
        repo.activate(id,hash);
        attempts.remove(id);
    }

    public AuthController.Profile profile(String email) {
        var user = repo.find(email,false).filter(AuthRepository.Account::active)
            .orElseThrow(() -> new Problem(401,"다시 로그인해 주세요."));
        return new AuthController.Profile(user.email(),user.nickname(),user.role());
    }
}
