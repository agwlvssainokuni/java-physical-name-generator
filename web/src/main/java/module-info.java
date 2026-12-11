/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

module cherry.pnamegen.web {
    requires cherry.pnamegen.core;
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.boot.actuator;
    requires spring.beans;
    requires spring.context;
    requires spring.web;
    requires spring.boot.security;
    requires org.apache.tomcat.embed.core;
    requires spring.security.config;
    requires spring.security.web;
    requires jakarta.validation;
    requires com.fasterxml.jackson.annotation;
    requires org.slf4j;
    requires static org.jspecify;
}
