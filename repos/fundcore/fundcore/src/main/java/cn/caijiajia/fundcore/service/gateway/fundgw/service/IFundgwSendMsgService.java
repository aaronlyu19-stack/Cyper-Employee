package cn.caijiajia.fundcore.service.gateway.fundgw.service;

/**
 * 资方请求fundgw 之前的特殊逻辑处理
 * @author machi
 */
public interface IFundgwSendMsgService {

    String preSendMsgHandle(String bank, String message);

}
