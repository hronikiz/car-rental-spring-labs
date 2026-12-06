package com.example.relations;

import jakarta.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class RelationsDemo implements CommandLineRunner {
    private final EntityManagerFactory emf;

    public RelationsDemo(EntityManagerFactory f) {
        emf = f;
    }

    public void run(String... x) {
        owningSideAndCascade();
        orphanRemoval();
        manyToMany();
    }

    private void owningSideAndCascade() {
        inTx(em -> {
            CustomerEntity c = new CustomerEntity("Ada", new Address("Chisinau", "Stefan cel Mare"));
            c.setProfile(new CustomerProfile("C-1"));
            ProductEntity p = new ProductEntity("Keyboard", new BigDecimal("50.00"));
            em.persist(p);
            OrderEntity o = new OrderEntity();
            c.addOrder(o);
            o.addItem(new OrderItemEntity(p, 2, new BigDecimal("50.00")));
            em.persist(c);
            em.persist(o);
            CustomerEntity second = new CustomerEntity("Lin", new Address("Chisinau", "Dacia"));
            em.persist(second);
            c.removeOrder(o);
            second.addOrder(o);
            System.out.println("owning FK changed to second customer; order id=" + o.getId());
        });
    }

    private void orphanRemoval() {
        inTx(em -> {
            OrderEntity o = em.createQuery("select o from OrderEntity o", OrderEntity.class).setMaxResults(1)
                    .getSingleResult();
            if (!o.getItems().isEmpty())
                o.removeItem(o.getItems().get(0));
        });
    }

    private void manyToMany() {
        inTx(em -> {
            OrderEntity o = em.createQuery("select o from OrderEntity o", OrderEntity.class).setMaxResults(1)
                    .getSingleResult();
            LabelEntity l = new LabelEntity("priority");
            em.persist(l);
            o.addLabel(l);
        });
    }

    private void inTx(java.util.function.Consumer<EntityManager> work) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            work.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
