package cn.caijiajia.channelcoreapi.api.handler.contract.channel.trip;

import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.contract.ContractListApiHandlerImpl;
import cn.caijiajia.channelcoreapi.constants.Method;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;


/**
 * 协议列表查询-携程
 */
@Service
public class TripContractListApiHandlerImpl extends ContractListApiHandlerImpl {

    @Override
    public String method() {
        return Method.TRIP_CONTRACT_LIST.getMethod();
    }

    @Override
    public ContractListQueryResp handle(ContractListQueryReq contractListQueryReq) {
        if(CollectionUtils.isNotEmpty(contractListQueryReq.getContractScenes())){
            ContractListQueryResp contractListQueryResp = new ContractListQueryResp();
            contractListQueryResp.setContractList(Lists.newArrayList());
            contractListQueryReq.getContractScenes().forEach(scene -> {
                contractListQueryReq.setContractScene(scene);
                ContractListQueryResp sceneContract = super.handle(contractListQueryReq);
                contractListQueryResp.getContractList().addAll(sceneContract.getContractList());
            });
            return contractListQueryResp;
        }else {
            return super.handle(contractListQueryReq);
        }
    }

}
