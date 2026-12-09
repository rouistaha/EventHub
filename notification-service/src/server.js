
const express = require("express");

const notificationController = require("./controllers/notificationController");
const { connectRabbitMQ } = require("./config/rabbitmq");
const { startConsumers } = require("./services/rabbitmqConsumer");

const {
    getAllNotifications,
    getParticipantNotifications
} = require("./controllers/notificationController");

const {
    authenticateToken,
    requireRoles
} = require("./middleware/authMiddleware");


const app = express();

app.use(express.json());

app.get(
    "/api/notifications",
    authenticateToken,
    requireRoles("ADMIN", "ORGANISATEUR"),
    notificationController.getAllNotifications
);

app.get(
    "/api/notifications/participant/:participantId",
    authenticateToken,
    requireRoles("PARTICIPANT", "ADMIN"),
    notificationController.getParticipantNotifications
);

app.get("/health", (req, res) => {
    res.json({ status: "UP" });
});

const PORT = process.env.PORT || 3000;

async function startServer() {
    try {
        await connectRabbitMQ();
        await startConsumers();

        app.listen(PORT, () => {
            console.log(`Notification Service running on port ${PORT}`);
        });
    } catch (error) {
        console.error("Failed to start Notification Service:", error);
        process.exit(1);
    }
}

startServer();
