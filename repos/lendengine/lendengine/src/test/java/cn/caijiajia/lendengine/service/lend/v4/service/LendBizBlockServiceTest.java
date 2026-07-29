package cn.caijiajia.lendengine.service.lend.v4.service;


import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock.BankBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class LendBizBlockServiceTest {

    @InjectMocks
    private LendBizBlockService lendBizBlockService;

    @Mock
    private RiskBizBlockV4Service riskBizBlockV4Service;

    @Mock
    private BankBizBlockV4Service bankBizBlockV4Service;

    @Mock
    private LendExecutionItemV4Repository lendExecutionItemV4Repository;

    @Mock
    private FacadeFundConfigClient facadeFundConfigClient;

    @Mock
    private ConfigFunctions configFunctions;

    private LendApplyInput lendApplyInput;
    private LendRiskBlockOutputForLendSubmit riskBlockOutputForLendSubmit;
    private LendRiskBlockOutputForLendSubmit bankBlockOutputForLendSubmit;

    @Before
    public void init() {
        riskBlockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        bankBlockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        MockitoAnnotations.initMocks(this);
        when(riskBizBlockV4Service.riskBizBlockForLendSubmit(any())).thenReturn(riskBlockOutputForLendSubmit);
        when(bankBizBlockV4Service.bankBizBlockForLendSubmit(any())).thenReturn(bankBlockOutputForLendSubmit);
    }


    @Test
    public void testBizBlockForLendSubmit() {
        // 初始化补件数据
        // IDENTIFICATION_INFO("身份证信息"),
        //CONTACT_INFO("通讯录信息"),
        // CONTACT_1("第一联系人"),
        //    CONTACT_2("第二联系人"),
        //    CONTACT_3("第三联系人"),
        //    CONTACT_4("第四联系人")
        ExecutionItemV2 identificationInfoForce = new ExecutionItemV2();
        identificationInfoForce.setCode("IDENTIFICATION_INFO");
        identificationInfoForce.setReason("身份证信息缺失");
        identificationInfoForce.setType(ExecutionItemTypeV2.FORCE.name());
        ExecutionItemV2 contactInfoForce = new ExecutionItemV2();
        contactInfoForce.setCode("CONTACT_INFO");
        contactInfoForce.setReason("通讯录信息缺失");
        contactInfoForce.setType(ExecutionItemTypeV2.FORCE.name());
        ExecutionItemV2 contact1Force = new ExecutionItemV2();
        contact1Force.setCode("CONTACT_1");
        contact1Force.setReason("第一联系人");
        contact1Force.setType(ExecutionItemTypeV2.FORCE.name());
        ExecutionItemV2 identificationInfoCommon = new ExecutionItemV2();
        identificationInfoCommon.setCode("IDENTIFICATION_INFO");
        identificationInfoCommon.setReason("身份证信息缺失");
        identificationInfoCommon.setType(ExecutionItemTypeV2.COMMON.name());
        ExecutionItemV2 contactInfoCommon = new ExecutionItemV2();
        contactInfoCommon.setCode("CONTACT_INFO");
        contactInfoCommon.setReason("通讯录信息缺失");
        contactInfoCommon.setType(ExecutionItemTypeV2.COMMON.name());
        ExecutionItemV2 contact1Common = new ExecutionItemV2();
        contact1Common.setCode("CONTACT_1");
        contact1Common.setReason("第一联系人");
        contact1Common.setType(ExecutionItemTypeV2.COMMON.name());

        lendApplyInput = new LendApplyInput();
        // 1. 重资产
        when(facadeFundConfigClient.userAccTypeCode(any())).thenReturn(UserAccTypeCode.HEAVY_ASSET);
        // 1) 全部通过
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        riskBlockOutputForLendSubmit.setRiskRespCode("通过");
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        bankBlockOutputForLendSubmit.setRiskRespCode("通过");
        LendRiskBlockOutputForLendSubmit blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.PASS && CollectionUtils.isEmpty(blockOutput.getExecutionItemV2List()));

        // 2) 风险未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        riskBlockOutputForLendSubmit.setRiskRespCode("阻断");
        List<ExecutionItemV2> riskExecutionList = new ArrayList<>();
        riskExecutionList.add(identificationInfoForce);
        riskExecutionList.add(contactInfoForce);
        riskBlockOutputForLendSubmit.setExecutionItemV2List(riskExecutionList);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        bankBlockOutputForLendSubmit.setRiskRespCode("通过");
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.BLOCK
                && CollectionUtils.isNotEmpty(blockOutput.getExecutionItemV2List())
                && blockOutput.getExecutionItemV2List().size() == 2);

        // 3) 资方未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        riskBlockOutputForLendSubmit.setRiskRespCode("通过");
        riskBlockOutputForLendSubmit.setExecutionItemV2List(null);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        bankBlockOutputForLendSubmit.setRiskRespCode("阻断");
        List<ExecutionItemV2> bankExecutionList = new ArrayList<>();
        bankExecutionList.add(identificationInfoForce);
        bankExecutionList.add(contactInfoForce);
        bankBlockOutputForLendSubmit.setExecutionItemV2List(bankExecutionList);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.PASS
                && CollectionUtils.isEmpty(blockOutput.getExecutionItemV2List()));

        // 4) 风险和资方都未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        riskBlockOutputForLendSubmit.setRiskRespCode("阻断");
        riskExecutionList = new ArrayList<>();
        riskExecutionList.add(identificationInfoForce);
        riskBlockOutputForLendSubmit.setExecutionItemV2List(riskExecutionList);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        bankBlockOutputForLendSubmit.setRiskRespCode("阻断");
        bankExecutionList = new ArrayList<>();
        bankExecutionList.add(identificationInfoForce);
        bankExecutionList.add(contact1Force);
        bankBlockOutputForLendSubmit.setExecutionItemV2List(bankExecutionList);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.BLOCK
                && CollectionUtils.isNotEmpty(blockOutput.getExecutionItemV2List())
                && blockOutput.getExecutionItemV2List().size() == 1);

        // 2. 轻资产
        when(facadeFundConfigClient.userAccTypeCode(any())).thenReturn(UserAccTypeCode.LIGHT_ASSET);
        when(configFunctions.isSwitchOnV2(any(), any())).thenReturn(true);
        // 1) 全部通过
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        riskBlockOutputForLendSubmit.setRiskRespCode("通过");
        riskBlockOutputForLendSubmit.setExecutionItemV2List(null);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        bankBlockOutputForLendSubmit.setRiskRespCode("通过");
        bankBlockOutputForLendSubmit.setExecutionItemV2List(null);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.PASS && CollectionUtils.isEmpty(blockOutput.getExecutionItemV2List()));

        // 2) 风险未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        riskBlockOutputForLendSubmit.setRiskRespCode("阻断");
        riskExecutionList = new ArrayList<>();
        riskExecutionList.add(identificationInfoForce);
        riskExecutionList.add(contactInfoForce);
        riskBlockOutputForLendSubmit.setExecutionItemV2List(riskExecutionList);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        bankBlockOutputForLendSubmit.setRiskRespCode("通过");
        bankBlockOutputForLendSubmit.setExecutionItemV2List(null);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.BLOCK
                && CollectionUtils.isNotEmpty(blockOutput.getExecutionItemV2List())
                && blockOutput.getExecutionItemV2List().size() == 2);

        // 3) 资方未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        riskBlockOutputForLendSubmit.setRiskRespCode("通过");
        riskBlockOutputForLendSubmit.setExecutionItemV2List(null);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        bankBlockOutputForLendSubmit.setRiskRespCode("阻断");
        bankExecutionList = new ArrayList<>();
        bankExecutionList.add(identificationInfoForce);
        bankExecutionList.add(contactInfoForce);
        bankBlockOutputForLendSubmit.setExecutionItemV2List(bankExecutionList);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.BLOCK
                && CollectionUtils.isNotEmpty(blockOutput.getExecutionItemV2List())
                && blockOutput.getExecutionItemV2List().size() == 2);

        // 4) 风险和资方都未通过，且有补件项
        riskBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        riskBlockOutputForLendSubmit.setRiskRespCode("阻断");
        riskExecutionList = new ArrayList<>();
        riskExecutionList.add(identificationInfoCommon);
        riskBlockOutputForLendSubmit.setExecutionItemV2List(riskExecutionList);
        bankBlockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        bankBlockOutputForLendSubmit.setRiskRespCode("阻断");
        bankExecutionList = new ArrayList<>();
        bankExecutionList.add(identificationInfoForce);
        bankExecutionList.add(contact1Force);
        bankBlockOutputForLendSubmit.setExecutionItemV2List(bankExecutionList);
        blockOutput = lendBizBlockService.bizBlockForLendSubmit(lendApplyInput);
        System.out.println(blockOutput);
        assert (blockOutput.getRiskBlockType() == LendRiskBlockType.BLOCK
                && CollectionUtils.isNotEmpty(blockOutput.getExecutionItemV2List())
                && blockOutput.getExecutionItemV2List().size() == 2);
    }
}