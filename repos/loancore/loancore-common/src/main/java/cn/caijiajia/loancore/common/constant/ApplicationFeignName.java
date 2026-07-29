package cn.caijiajia.loancore.common.constant;

/**
 * 服务名称
 * @author zfl
 * @date 2025/3/8 17:12
 */
public interface ApplicationFeignName {

    String APPLICATION_FEIGN_NAME = "${feign.loancore.name:xdloancore}";
}
