
const fs = require("fs/promises");
const path = require("path");

const filePath = path.join(
    __dirname,
    "../../data/notifications.json"
);

async function getNotifications() {
    try {
        const data = await fs.readFile(filePath, "utf8");
        return JSON.parse(data);
    } catch (error) {
        if (error.code === "ENOENT") {
            await fs.writeFile(filePath, "[]");
            return [];
        }
        throw error;
    }
}

async function saveNotification(notification) {
    const notifications = await getNotifications();

    const newNotification = {
        id: Date.now().toString() + Math.random().toString(16).slice(2),
        ...notification,
        createdAt: new Date().toISOString()
    };

    notifications.push(newNotification);

    await fs.writeFile(
        filePath,
        JSON.stringify(notifications, null, 2)
    );

    console.log("Notification saved:", newNotification);

    return newNotification;
}

async function getNotificationsByParticipant(participantId) {
    const notifications = await getNotifications();

    return notifications.filter(
        notification => notification.participantId === participantId
    );
}

module.exports = {
    getNotifications,
    saveNotification,
    getNotificationsByParticipant
};
