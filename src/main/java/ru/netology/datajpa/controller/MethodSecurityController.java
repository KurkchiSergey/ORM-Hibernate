package ru.netology.datajpa.controller;

import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/methods")
public class MethodSecurityController {

    // GET /methods/read — только для роли READ.
    // @Secured — аннотация Spring Security, роль указывается с префиксом ROLE_.
    @GetMapping("/read")
    @Secured("ROLE_READ")
    public String read() {
        return "Метод доступен пользователям с ролью READ. Вы вошли как: " + currentUsername();
    }

    // GET /methods/write — только для роли WRITE.
    // @RolesAllowed — стандартная аннотация Jakarta (JSR-250)
    @GetMapping("/write")
    @RolesAllowed("WRITE")
    public String write() {
        return "Метод доступен пользователям с ролью WRITE. Вы вошли как: " + currentUsername();
    }

    // GET /methods/write-or-delete — нужна хотя бы одна из ролей WRITE или DELETE.
    // @PreAuthorize проверяет выражение SpEL до вызова метода.
    @GetMapping("/write-or-delete")
    @PreAuthorize("hasAnyRole('WRITE', 'DELETE')")
    public String writeOrDelete() {
        return "Метод доступен пользователям с ролью WRITE или DELETE. Вы вошли как: " + currentUsername();
    }

    // GET /methods/hello?username=reader — только если username совпадает
    // с именем вошедшего пользователя.
    // #username — параметр метода, authentication.name — имя из объекта Authentication,
    @GetMapping("/hello")
    @PreAuthorize("#username == authentication.name")
    public String hello(@RequestParam String username) {
        return "Привет, " + username + "! Имя в запросе совпадает с именем вошедшего пользователя.";
    }

    // Тот же объект Authentication можно получить в коде напрямую
    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
