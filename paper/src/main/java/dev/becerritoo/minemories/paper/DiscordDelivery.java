package dev.becerritoo.minemories.paper;

/** 服务端发布接口。具体实现负责投递图片和说明，调用方负责游戏内反馈。 */
interface DiscordDelivery {
    /** 同步等待投递结果；由后台任务调用，不在服务器主线程等待网络响应。 */
    Result send(Settings settings, TicketService.PhotoTicket ticket,
                ImageSanitizer.SanitizedImage image, String caption,
                boolean includeCoordinates);

    String description();

    record Result(boolean success, String reason) {
    }
}
