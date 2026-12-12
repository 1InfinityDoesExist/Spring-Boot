package com.codivora.intro.service;

public interface NotificationGateway {

  String channel();

  String send(String recipient, String message);
}
