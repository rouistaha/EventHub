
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

        const notifications =
            await notificationService
                .getNotificationsByParticipant(participantId);

        res.status(200).json(notifications);
    } catch (error) {
        res.status(500).json({
            message: "Failed to retrieve participant notifications"
        });
    }
}

module.exports = {
    getAllNotifications,
    getParticipantNotifications
};
