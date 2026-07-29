package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.trade.common.bpm.domain.BpmTransExample;
import cn.caijiajia.trade.common.bpm.domain.BpmTransWithBLOBs;
import cn.caijiajia.trade.common.bpm.mapper.BpmTransMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BpmRepositoryImpl implements BpmRepository {

    @Autowired
    private BpmTransMapper bpmTransMapper;

    public List<BpmTransWithBLOBs> selectBpmProcessingItem(String processKey, String bizSerial, String bizDimension){
        // 查询是否有问完成的bpm审批的商户号提交
        Assert.hasText(processKey,"processKey不能为空");
        BpmTransExample example = new BpmTransExample();
        BpmTransExample.Criteria criteria = example.createCriteria();
        criteria.andBpmProcessKeyEqualTo(processKey).andBpmStatusIsNotNull();;
        if (StringUtils.isNotBlank(bizSerial)){
            criteria.andBizSerialEqualTo(bizSerial);
        }
        if (StringUtils.isNotBlank(bizDimension)){
            criteria.andBizDimensionEqualTo(bizDimension);
        }
        List<BpmTransWithBLOBs>  bpmTransWithBLOBs = bpmTransMapper.selectByExampleWithBLOBs(example);
        return bpmTransWithBLOBs;
    }

    @Override
    public BpmTransWithBLOBs getOrderNo(String orderNo) {
        Args.notBlank(orderNo, "orderNo");

        BpmTransExample example = new BpmTransExample();
        BpmTransExample.Criteria criteria = example.createCriteria();
        criteria.andBpmOrderNoEqualTo(orderNo);

        List<BpmTransWithBLOBs>  bpmTransWithBLOBs = bpmTransMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(bpmTransWithBLOBs)) {
            return null;
        }
        BpmTransWithBLOBs bpmTransWithBLOBs1 = bpmTransWithBLOBs.get(0);
        return bpmTransWithBLOBs1;
    }

    @Override
    public BpmTransDo getBizDimensionBizSerial(String bizDimension, String bizSerial) {
        Args.notBlank(bizDimension, "bizDimension");
        Args.notBlank(bizSerial, "bizSerial");

        BpmTransExample example = new BpmTransExample();
        BpmTransExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);
        criteria.andBizDimensionEqualTo(bizDimension);

        List<BpmTransWithBLOBs>  bpmTransWithBLOBsList = bpmTransMapper.selectByExampleWithBLOBs(example);

        if (CollectionUtils.isEmpty(bpmTransWithBLOBsList)) {
            return null;
        }
        BpmTransWithBLOBs bpmTransWithBLOBsDB = bpmTransWithBLOBsList.get(0);
        return convertBpmTransWithBLOBs2BpmTransDo(bpmTransWithBLOBsDB);
    }

    @Override
    public PageInfo<BpmTransDo> listByProcessKeyBizSerialDesc(String bpmProcessKey, String bizSerial, Integer pageNum, Integer pageSize) {
        Args.notBlank(bpmProcessKey, "bpmProcessKey");
        Args.notBlank(bizSerial, "bizSerial");

        BpmTransExample example = new BpmTransExample();
        example.setOrderByClause("id desc");
        BpmTransExample.Criteria criteria = example.createCriteria();
        criteria.andBpmProcessKeyEqualTo(bpmProcessKey);
        criteria.andBizSerialEqualTo(bizSerial);

        Page<BpmTransWithBLOBs> bpmTransWithBLOBsPage = PageHelper.startPage(pageNum, pageSize);
        bpmTransMapper.selectByExampleWithBLOBs(example);

        return map2BpmTransDoPageInfo(bpmTransWithBLOBsPage);
    }

    private PageInfo<BpmTransDo> map2BpmTransDoPageInfo(Page<BpmTransWithBLOBs> bpmTransWithBLOBsPage) {
        List<BpmTransWithBLOBs> bpmTransWithBLOBsList = bpmTransWithBLOBsPage.getResult();

        List<BpmTransDo> bpmTransDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(bpmTransWithBLOBsList)) {
            bpmTransDoList = bpmTransWithBLOBsList.stream()
                    .map(this::convertBpmTransWithBLOBs2BpmTransDo)
                    .collect(Collectors.toList());
        }
        PageInfo<BpmTransDo> pageInfo = new PageInfo<>(bpmTransDoList);
        int pageNumResp = bpmTransWithBLOBsPage.getPageNum();
        pageInfo.setPageNum(pageNumResp);
        pageInfo.setPageSize(bpmTransWithBLOBsPage.getPageSize());
        // 总页数
        int pages = bpmTransWithBLOBsPage.getPages();
        pageInfo.setPages(pages);
        pageInfo.setTotal(bpmTransWithBLOBsPage.getTotal());
        pageInfo.setHasNextPage(pageNumResp < pages);

        return pageInfo;
    }

    private BpmTransDo convertBpmTransWithBLOBs2BpmTransDo(BpmTransWithBLOBs bpmTransWithBLOBs) {
        if (Objects.isNull(bpmTransWithBLOBs)) {
            return null;
        }

        BpmTransDo bpmTransDo = new BpmTransDo();
        BeanUtils.copyProperties(bpmTransWithBLOBs, bpmTransDo);

        return bpmTransDo;
    }
}
