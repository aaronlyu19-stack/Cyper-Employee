package cn.caijiajia.fundcore.controller;

import cn.caijiajia.fundcore.bo.reconv2.ReconInitiatorDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.recon.reconV2.FundStandardFileRecordService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Api(description = "对账相关api")
@RestController
@Slf4j
public class ReconController {
    @Autowired
    private FundStandardFileRecordService fundStandardFileRecordService;

    /**
     * 触发标准化对账文件落库repay_recon和lend_recon
     * @return
     */
    @RequestMapping(value = "/recon/trigger_fund_standard_file_record", method = RequestMethod.POST)
    public void triggerStandardFileRecon(@RequestBody ReconInitiatorDto reconInitiatorDto) {
        DbKeyThreadlocalStore.setBankThreadLocal(reconInitiatorDto.getBank());
        try {
            fundStandardFileRecordService.recon(reconInitiatorDto);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}

