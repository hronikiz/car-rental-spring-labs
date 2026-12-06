package com.example.orders.jpa;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class JdbcOrderStore implements OrderStore {
    private final JdbcTemplate jdbc;

    public JdbcOrderStore(JdbcTemplate j) {
        jdbc = j;
    }

    public void save(Order o) {
        jdbc.update("""
                insert into orders(id, email, phone, total)
                values (?, ?, ?, ?)
                on conflict (id) do update set
                    email = excluded.email,
                    phone = excluded.phone,
                    total = excluded.total
                """,
                o.id(), o.email(), o.phone(), o.total());
    }

    public Optional<Order> findById(long id) {
        return jdbc
                .query("""
                                select id, email, phone, total
                                from orders
                                where id = ?
                                """,
                        (rs, n) -> new Order(rs.getLong("id"), rs.getString("email"), rs.getString("phone"),
                                rs.getBigDecimal("total")),
                        id)
                .stream().findFirst();
    }
}
