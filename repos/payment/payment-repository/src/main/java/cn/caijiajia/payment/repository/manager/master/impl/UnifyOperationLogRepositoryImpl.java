package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.bo.mgr.operationlog.OperationLogDo;
import cn.caijiajia.payment.repository.dto.UnifyOperationLog;
import cn.caijiajia.payment.repository.dto.UnifyOperationLogExample;
import cn.caijiajia.payment.repository.manager.master.IUnifyOperationLogRepository;
import cn.caijiajia.payment.repository.master.UnifyOperationLogPaymentMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class UnifyOperationLogRepositoryImpl implements IUnifyOperationLogRepository {

    @Autowired
    private UnifyOperationLogPaymentMapper unifyOperationLogPaymentMapper;

    @Override
    public PageInfo<OperationLogDo> listByBankCodeOrRuleIdStatus(String bizType, String bizNo, Integer pageNum, Integer pageSize) {
        UnifyOperationLogExample example = new UnifyOperationLogExample();
        example.createCriteria()
                .andBizTypeEqualTo(bizType)
                .andBizNoEqualTo(bizNo);
        example.setOrderByClause("id desc");

        Page<UnifyOperationLog> unifyOperationLogWithBLOBsPage = PageHelper.startPage(pageNum, pageSize);
        unifyOperationLogPaymentMapper.selectByExampleWithBLOBs(example);

        return convert2PageInfo(unifyOperationLogWithBLOBsPage);
    }

    @Override
    public void batchInsert(List<OperationLogDo> operationLogDoList) {

        operationLogDoList.forEach(operationLogDo -> {
            UnifyOperationLog unifyOperationLogWithBLOBs = new UnifyOperationLog();
            BeanUtils.copyProperties(operationLogDo, unifyOperationLogWithBLOBs);
            unifyOperationLogPaymentMapper.insertSelective(unifyOperationLogWithBLOBs);
        });

    }


    private PageInfo<OperationLogDo> convert2PageInfo(Page<UnifyOperationLog> unifyOperationLogWithBLOBsPage) {
        PageInfo<OperationLogDo> operationLogDoPageInfo = new PageInfo<>();
        // 数据信息
        List<UnifyOperationLog> unifyOperationLogWithBLOBsList = unifyOperationLogWithBLOBsPage.getResult();
        List<OperationLogDo> operationLogDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(unifyOperationLogWithBLOBsList)) {
            operationLogDoList = unifyOperationLogWithBLOBsList.stream()
                    .map(accountTransInfoImportRuleConfig -> {
                        OperationLogDo operationLogDo = new OperationLogDo();
                        BeanUtils.copyProperties(accountTransInfoImportRuleConfig, operationLogDo);
                        return operationLogDo;
                    })
                    .collect(Collectors.toList());
        }
        operationLogDoPageInfo.setList(operationLogDoList);

        // 分页信息
        int pageNumResp = unifyOperationLogWithBLOBsPage.getPageNum();
        operationLogDoPageInfo.setPageNum(pageNumResp);
        operationLogDoPageInfo.setPageSize(unifyOperationLogWithBLOBsPage.getPageSize());
        // 总页数
        int pages = unifyOperationLogWithBLOBsPage.getPages();
        operationLogDoPageInfo.setPages(pages);
        operationLogDoPageInfo.setTotal(unifyOperationLogWithBLOBsPage.getTotal());
        operationLogDoPageInfo.setHasNextPage(pageNumResp < pages);

        return operationLogDoPageInfo;
    }
}
