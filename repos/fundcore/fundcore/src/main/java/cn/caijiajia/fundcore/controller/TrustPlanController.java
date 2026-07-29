package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.job.file.mucfc.MucfcRepayDetailFileTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class TrustPlanController {
    @Autowired
    private FundCoreService fundCoreService;

    /**
     * 信托余额查询assetid列表
     *
     * @return
     */
    @RequestMapping(value = "/queryTrustAssetId", method = RequestMethod.GET)
    public Map<String, List<Map<String, String>>> queryTrustAssetId() {
        return fundCoreService.queryTrustAssetId();
    }


}

