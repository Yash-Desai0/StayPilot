package app.staypilot.access;

import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
class DemoAccounts implements ApplicationRunner {
    private final JdbcClient db;
    private final PasswordEncoder encoder;
    private final Environment env;

    DemoAccounts(JdbcClient db, PasswordEncoder encoder, Environment env) {
        this.db = db;
        this.encoder = encoder;
        this.env = env;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var a = hotel("10000000-0000-4000-8000-000000000001", "Ahmedabad Central", "Courtyard king");
        var b = hotel("10000000-0000-4000-8000-000000000002", "Surat Riverside", "River view twin");
        staff("owner", "Asha", "OWNER", a, b);
        staff("ketan", "Ketan", "RECEPTIONIST", a);
        staff("mohan", "Mohan", "RECEPTIONIST", a);
        staff("nisha", "Nisha", "HOUSEKEEPING", a);
    }

    private UUID hotel(String key, String name, String label) {
        var id = UUID.fromString(key);
        db.sql("INSERT INTO hotel(id,name) VALUES (?,?) ON CONFLICT (id) DO NOTHING")
                .params(id, name).update();
        db.sql("INSERT INTO room(hotel_id,number,label) VALUES (?,'204',?) ON CONFLICT (hotel_id,number) DO NOTHING")
                .params(id, label).update();
        db.sql("""
                INSERT INTO room(hotel_id,number,label,capacity,rate_paise) VALUES
                (?, '205', 'Garden suite', 4, 540000),
                (?, '206', 'Studio single', 1, 210000)
                ON CONFLICT (hotel_id,number) DO NOTHING
                """).params(id, id).update();
        return id;
    }

    private void staff(String login, String name, String role, UUID... hotels) {
        var password = env.getRequiredProperty("DEMO_" + login.toUpperCase(java.util.Locale.ROOT));
        if (password.length() < 16) throw new IllegalStateException("Use generated demo credentials");
        var id = db.sql("""
                INSERT INTO app_user(login,display_name,password_hash) VALUES (?,?,?)
                ON CONFLICT (login) DO UPDATE SET password_hash = excluded.password_hash
                RETURNING id
                """).params(login, name, encoder.encode(password)).query(UUID.class).single();
        for (UUID hotel : hotels) {
            db.sql("INSERT INTO membership(user_id,hotel_id,role) VALUES (?,?,?) ON CONFLICT DO NOTHING")
                    .params(id, hotel, role).update();
        }
    }
}
