package cn.caijiajia.fundcore.service.gateway.fundgw.service;


import org.springframework.stereotype.Service;

/**
 * @author machi
 */

@Service
public class DefaultFundgwSendMsgServiceImpl implements IFundgwSendMsgService {
    @Override
    public String preSendMsgHandle(String bank, String message) {
        return message;
    }
}
