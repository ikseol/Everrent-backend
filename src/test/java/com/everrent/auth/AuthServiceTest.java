package com.everrent.auth;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.mail.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    static class Fake extends AuthRepository {
        String hash, password;
        boolean active, cooling;
        Fake() { super(null); }
        @Override long insert(String email,String pw,String nickname,String phone) {
            password=pw; return 1;
        }
        @Override Optional<Account> find(String email, boolean lock) {
            return Optional.of(new Account(1,email,"test",password,active?"ACTIVE":"PENDING_VERIFICATION","USER",active));
        }
        @Override boolean cooling(long id) { return cooling; }
        @Override void issue(long id,String email,String encoded) { hash=encoded; }
        @Override Optional<String> latest(long id) { return Optional.ofNullable(hash); }
        @Override void activate(long id,String encoded) { active=true; }
    }
    Fake repo = new Fake();
    String email="test@example.com";
    String code;
    BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(4);
    AuthService auth = new AuthService(repo,encoder,new MailSender(){
        public void send(SimpleMailMessage... messages) {
            code=messages[0].getText().split(" ")[1];
        }
    });
    void signup() { auth.register(new AuthController.Signup(email,"test-password","test",null)); }
    @Test void verifyOnce() {
        signup();
        assertTrue(encoder.matches("test-password",repo.password));
        assertTrue(encoder.matches(code,repo.hash));
        assertThrows(AuthService.Problem.class,()->auth.profile(email));
        auth.verify(email,code);
        assertEquals(email,auth.profile(email).email());
        assertThrows(AuthService.Problem.class,()->auth.verify(email,code));
    }
    @Test void limitAndResend() {
        signup();
        String wrong=code.equals("000000")?"111111":"000000";
        for(int i=0;i<5;i++) assertThrows(AuthService.Problem.class,()->auth.verify(email,wrong));
        assertEquals(429,assertThrows(AuthService.Problem.class,()->auth.verify(email,code)).status);
        repo.cooling=true;
        assertThrows(AuthService.Problem.class,()->auth.resend(email));
        repo.cooling=false;
        auth.resend(email);
        auth.verify(email,code);
        assertTrue(repo.active);
    }
    @Test void expired() {
        signup(); repo.hash=null;
        assertThrows(AuthService.Problem.class,()->auth.verify(email,code));
        assertFalse(repo.active);
    }
    @Test void normalizeEmail() { assertEquals(email,AuthService.normalize(" Test@Example.COM ")); }
    @Test void loginOnlyAfterVerification() {
        signup();
        var accounts=new SecurityConfig().accounts(repo);
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class,
            ()->accounts.loadUserByUsername(email));
        auth.verify(email,code);
        assertEquals(email,accounts.loadUserByUsername(email).getUsername());
    }
}
