
const { getChannel } = require("../config/rabbitmq");
const { saveNotification } = require("./notificationService");

async function startConsumers() {
    const channel = getChannel();

    // Notification when a reservation is created
    await channel.consume("reservation.created", async (message) => {
        if (!message) return;

        try {
            const reservation = JSON.parse(
                message.content.toString()
            );

            await saveNotification({
                type: "RESERVATION_CREATED",
                participantId: reservation.participantId,
                eventId: reservation.eventId,
                reservationId: reservation.reservationId,
                message: `Your reservation for event ${reservation.eventId} has been confirmed.`
            });

            channel.ack(message);

        } catch (error) {
            console.error("Reservation notification error:", error);
            channel.nack(message, false, false);
        }
    });

    // Notification when a reservation is cancelled
    await channel.consume("reservation.cancelled", async (message) => {
        if (!message) return;

        try {
            const reservation = JSON.parse(
                message.content.toString()
            );

            await saveNotification({
                type: "RESERVATION_CANCELLED",
                participantId: reservation.participantId,
                eventId: reservation.eventId,
                reservationId: reservation.reservationId,
                message: `Your reservation for event ${reservation.eventId} has been cancelled.`
            });

            channel.ack(message);

        } catch (error) {
            console.error("Cancellation notification error:", error);
            channel.nack(message, false, false);
        }
    });

    console.log("Listening for reservation events...");
}

module.exports = { startConsumers };
