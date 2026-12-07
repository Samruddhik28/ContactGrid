package com.scm.SmartContactManager.Helper;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpSession;

@Component("sessionHelper")
public class SessionHelper {

    public static void removeMessage() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpSession session = attributes.getRequest().getSession();
                session.removeAttribute("message");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}