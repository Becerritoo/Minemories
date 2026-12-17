package dev.becerritoo.minemories.paper;

/** 协议 6 只有一个成功标记；消息分别报告地图和 Discord 的实际结果。 */
record DeliveryResult(boolean success, String message) {
    static DeliveryResult of(boolean printRequested, boolean printed, boolean publish, DiscordDelivery.Result discord) {
        String message = printRequested ? (printed ? "Instax impresa." : "No se entregó la Instax.") : "";
        if (publish) {
            message += (message.isEmpty() ? "" : " ") + (discord.success()
                    ? "Recuerdo publicado en Discord." : "Discord: " + discord.reason());
        }
        if (message.isEmpty()) message = "Fotografía procesada sin impresión.";
        return new DeliveryResult((!printRequested || printed) && (!publish || discord.success()), message);
    }
}
