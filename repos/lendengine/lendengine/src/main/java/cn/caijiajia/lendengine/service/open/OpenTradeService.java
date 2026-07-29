package cn.caijiajia.lendengine.service.open;

import cn.caijiajia.lendengine.common.preloan.PreLoanInfoResp;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 开放服务提供
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 **/
@Slf4j
@Service
public class OpenTradeService {

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private ModelMapper modelMapper;

    public PreLoanInfoResp queryPreLoanInfo(String uid) {
        PreLoanInfoResp resp = new PreLoanInfoResp();
        List<PreLoanInfoResp.PreLoanInfo> preLoanInfoList = Lists.newArrayList();
        List<PendingLendRequest> preLendRequestList = pendingLendRequestService.getPreLoanRequestListByUid(uid);
        if (CollectionUtils.isNotEmpty(preLendRequestList)) {
            for (PendingLendRequest request : preLendRequestList) {
                PreLoanInfoResp.PreLoanInfo preLoanInfo = modelMapper.map(request, PreLoanInfoResp.PreLoanInfo.class);
                preLoanInfoList.add(preLoanInfo);
            }
            resp.setPreLoanInfoList(preLoanInfoList);
        }
        return resp;
    }

}
