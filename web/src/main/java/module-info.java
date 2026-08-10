module cherry.pnamegen.web {
    requires cherry.pnamegen.core;
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.boot.actuator;
    requires spring.beans;
    requires spring.context;
    requires spring.web;
    requires spring.security.config;
    requires spring.security.web;
    requires jakarta.validation;
    requires com.fasterxml.jackson.annotation;
    requires org.slf4j;
    requires static org.jspecify;
}
