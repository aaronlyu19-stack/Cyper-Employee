package cn.caijiajia.lendengine.common.constant;


/**
 * 钉钉通知处理枚举
 */
public enum DingNoticeItemEnum {


    /**
     * 资金熔断管理操作通知
     */
    LEND_FUSE_CONFIG("资金管理平台->放款管理→资金熔断管理", "lendFuseHoldConfigDingNoticeService"),

    /**
     * 资金延迟放款管理操作通知
     */
    LEND_HOLD_CONFIG("资金管理平台->放款管理→资金延迟放款管理", "lendFuseHoldConfigDingNoticeService");

    private String desc;


    private String processService;

    DingNoticeItemEnum(String desc, String processService) {
        this.desc = desc;
        this.processService = processService;
    }

    /**
     * 获取描述信息
     *
     * @return
     */
    public String getDesc() {
        return desc;
    }


    /**
     * 获取处理类
     *
     * @return 处理类名
     */
    public String getProcessService() {
        return processService;
    }

    /**
     * 获取服务处理类
     *
     * @param scene
     * @return
     */
    public static String getServiceBeanName(String scene) {
        for (DingNoticeItemEnum serviceEnum : DingNoticeItemEnum.values()) {
            if (serviceEnum.name().equals(scene)) {
                return serviceEnum.getProcessService();
            }
        }
        return null;
    }
}
