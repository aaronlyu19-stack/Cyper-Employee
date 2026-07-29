package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq;
import cn.caijiajia.loancore.common.resp.FileIncomeNoticeResp;
import cn.caijiajia.loancore.component.bo.income.FileIncomeBO;
import cn.caijiajia.loancore.component.mapper.LoanFileIncomeMapper;
import cn.caijiajia.loancore.component.service.income.FileIncomeService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 文件入账
 *
 * @author wangzhicheng
 **/
@Api("文件入账")
@RestController
public class FileIncomeController {

    @Autowired
    private FileIncomeService fileIncomeService;

    /**
     * 文件入账通知
     *
     * @param req 入账通知请求
     * @return 入账通知响应
     */
    @PostMapping(value = "/fileIncomeNotice", produces = "application/json;charset=UTF-8")
    public FileIncomeNoticeResp fileIncomeNotice(@RequestBody @Valid FileIncomeNoticeReq req) {
        List<FileIncomeBO> fileIncomeBOS = LoanFileIncomeMapper.INSTANCE.convertFileIncomeBO(req);
        return fileIncomeService.fileIncomeNotice(req.getBatchNo(), fileIncomeBOS);
    }
}
