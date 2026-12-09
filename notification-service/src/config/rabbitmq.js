
const amqp = require("amqplib");

let connection;
let channel;

async function connectRabbitMQ() {
    connection = await amqp.connect({
        protocol: "amqp",
        hostname: process.env.RABBITMQ_HOST || "localhost",
        port: Number(process.env.RABBITMQ_PORT || 5672),
        username: process.env.RABBITMQ_USER || "eventhub",
        password: process.env.RABBITMQ_PASSWORD || "eventhub123"
    });

    channel = await connection.createChannel();

    await channel.assertQueue("reservation.created", {
        durable: true
    });

    await channel.assertQueue("reservation.cancelled", {
        durable: true
    });

    console.log("Connected to RabbitMQ");
    return channel;
}

function getChannel() {
    if (!channel) {
        throw new Error("RabbitMQ channel is not initialized");
    }

    return channel;
}

module.exports = {
    connectRabbitMQ,
    getChannel
};
