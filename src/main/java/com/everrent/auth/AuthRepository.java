package com.everrent.auth;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AuthRepository {
    private final JdbcClient sql;
    AuthRepository(JdbcClient sql) { this.sql = sql; }

    record Account(long id, String email, String nickname, String hash, String status, String role, boolean verified) {
        boolean active() { return verified && status.equals("ACTIVE"); }
    }

    Optional<Account> find(String email, boolean lock) {
        return sql.sql("""
            SELECT id, email, nickname, password_hash, status, role, email_verified_at IS NOT NULL
            FROM users WHERE email = ?
            """ + (lock ? " FOR UPDATE" : "")).param(email)
            .query((rs, n) -> new Account(rs.getLong(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getString(6), rs.getBoolean(7))).optional();
    }

    long insert(String email, String hash, String nickname, String phone) {
        return sql.sql("""
            INSERT INTO users(email,password_hash,nickname,phone)
            VALUES (?,?,?,NULLIF(?,'')) RETURNING id
            """).params(email, hash, nickname, phone).query(Long.class).single();
    }

    boolean cooling(long id) {
        return sql.sql("""
            SELECT EXISTS(SELECT 1 FROM email_verifications
            WHERE user_id=? AND created_at > clock_timestamp() - interval '60 seconds')
            """).param(id).query(Boolean.class).single();
    }

    void issue(long id, String email, String hash) {
        sql.sql("DELETE FROM email_verifications WHERE user_id=? AND verified_at IS NULL")
            .param(id).update();
        sql.sql("""
            INSERT INTO email_verifications(user_id,email,token_hash,expires_at)
            VALUES (?,?,?,clock_timestamp()+interval '10 minutes')
            """).params(id,email,hash).update();
    }

    Optional<String> latest(long id) {
        return sql.sql("""
            SELECT token_hash FROM email_verifications WHERE user_id=? AND verified_at IS NULL
            AND expires_at>clock_timestamp() ORDER BY id DESC LIMIT 1
            """).param(id).query(String.class).optional();
    }

    void activate(long id, String hash) {
        int rows = sql.sql("""
            UPDATE email_verifications SET verified_at=clock_timestamp()
            WHERE user_id=? AND token_hash=? AND verified_at IS NULL AND expires_at>clock_timestamp()
            """).params(id,hash).update();
        if (rows != 1) throw new AuthService.Problem(400, "인증번호가 만료되었습니다.");
        sql.sql("UPDATE users SET status='ACTIVE',email_verified_at=clock_timestamp() WHERE id=?")
            .param(id).update();
    }
}
