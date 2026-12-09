
const notificationService = require("../services/notificationService");

async function getAllNotifications(req, res) {
    try {
        const notifications =
            await notificationService.getNotifications();

        res.status(200).json(notifications);
    } catch (error) {
        res.status(500).json({
            message: "Failed to retrieve notifications"
        });
    }
}

async function getParticipantNotifications(req, res) {
    try {
        const { participantId } = req.params;

        console.log("Searching notifications for:", participantId);

        const notifications =
            await notificationService
                .getNotificationsByParticipant(participantId);

        console.log("Notifications found:", notifications.length);

        res.status(200).json(notifications);

    } catch (error) {
        console.error("Participant notification retrieval error:", error);

        res.status(500).json({
            message: "Failed to retrieve participant notifications",
            error: error.message
        });
    }
}

module.exports = {
    getAllNotifications,
    getParticipantNotifications
};
