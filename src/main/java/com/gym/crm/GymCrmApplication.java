package com.gym.crm;

import com.gym.crm.config.AppConfig;
import com.gym.crm.service.GymFacade;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public final class GymCrmApplication {
    private GymCrmApplication() {
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            context.getBean(GymFacade.class);
        }
    }
}

