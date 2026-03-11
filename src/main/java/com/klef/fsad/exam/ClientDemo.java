package com.klef.fsad.exam;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import java.util.*;

public class ClientDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Hibernate HQL Demo with H2 Database ===\n");
        
        // 1. Create SessionFactory (bare minimum configuration)
        SessionFactory factory = new Configuration()
            .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
            .setProperty("hibernate.connection.url", "jdbc:h2:mem:fsadexam") // In-memory DB
            .setProperty("hibernate.connection.username", "sa")
            .setProperty("hibernate.connection.password", "")
            .setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
            .setProperty("hibernate.hbm2ddl.auto", "update")
            .setProperty("hibernate.show_sql", "true")
            .addAnnotatedClass(Booking.class)
            .buildSessionFactory();
        
        Session session = null;
        Transaction tx = null;
        
        try {
            session = factory.openSession();
            tx = session.beginTransaction();
            
            Booking b1 = new Booking("John", new Date(), "CONFIRMED");
            Booking b2 = new Booking("Jane", new Date(), "PENDING");
            Booking b3 = new Booking("Bob", new Date(), "CONFIRMED");
            Booking b4 = new Booking("Alice", new Date(), "CANCELLED");

            session.save(b1);
            session.save(b2);
            session.save(b3);
            session.save(b4);
            
            tx.commit();
            session.close();
            
            System.out.println(" 4 records inserted ");

            session = factory.openSession();
            String hql = "FROM Booking WHERE status = ?1";
            Query<Booking> query = session.createQuery(hql, Booking.class);
            query.setParameter(1, "CONFIRMED"); // Positional parameter
            
            List<Booking> bookings = query.list();
            
            System.out.println(" Bookings with CONFIRMED status :");
            for (Booking b : bookings) {
                System.out.println("ID: " + b.getId() + 
                                 " | Name: " + b.getName() + 
                                 " | Date: " + b.getDate() + 
                                 " | Status: " + b.getStatus());
            }
            
            session.close();
            
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
            factory.close();
        }
    }
}