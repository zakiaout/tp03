package com.bibliotech.persistence;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class JpaLifecycle implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        JpaUtil.initialiser();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JpaUtil.close();
    }
}

