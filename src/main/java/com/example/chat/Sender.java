package com.example.chat;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class Sender {

    private final static String QUEUE_NAME = "test.queue";

    public static void main(String[] args) throws Exception {

        // RabbitMQ connection
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost"); // default guest/guest
        factory.setUsername("guest");
        factory.setPassword("guest");

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            // Declare queue
            channel.queueDeclare(QUEUE_NAME, false, false, false, null);

            String message = "Hello RabbitMQ!";
            channel.basicPublish("", QUEUE_NAME, null, message.getBytes());

            System.out.println("Sent: " + message);
        }
    }
}