package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.work.CustomerWorkCreateReq;
import cn.caijiajia.customercenter.customer.po.CustomerCompanyInfo;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerCompanyInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerWorkInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerWorkService;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户职业服务接口实现
 *
 * @author 付晓飞
 * @date 2024/5/17 2:38 下午
 */
@Service
public class CustomerWorkServiceImpl implements ICustomerWorkService {

    @Resource
    private CustomerCompanyInfoRepo customerCompanyInfoRepo;

    @Resource
    private CustomerWorkInfoRepo customerWorkInfoRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CustomerSnapshotService snapshotService;

    /**
     * 保存用户职业信息
     * @param workCreateReq     工作创建请求
     * @return  保存数据条数
     */
    @Override
    public int saveCustomerWork(CustomerWorkCreateReq workCreateReq) {
        final CustomerWorkInfo workInfo = modelMapper.map(workCreateReq, CustomerWorkInfo.class);
        CustomerCompanyInfo customerCompanyInfo = modelMapper.map(workCreateReq, CustomerCompanyInfo.class);
        customerCompanyInfoRepo.saveByHints(customerCompanyInfo, new Hints<CustomerCompanyInfo>().ignoreNullValue(true));
        return customerWorkInfoRepo.saveByHints(workInfo, new Hints<CustomerWorkInfo>().ignoreNullValue(true));
    }

    /**
     * 查询用户职业信息
     * @param uid           用户id
     * @param channel       渠道
     */
    @Override
    public List<CustomerWorkInfo> findWorkInfo(String uid, String channel, boolean queryHistory) {
        final List<CustomerWorkInfo> workInfoList = customerWorkInfoRepo.findAll(uid, channel);
        if (workInfoList == null || workInfoList.isEmpty()) {
            return null;
        }
        workInfoList.sort((w1, w2) -> w2.getCreatedAt().compareTo(w1.getCreatedAt()));
        if (queryHistory) {
            return workInfoList;
        }
        return workInfoList.subList(0, 1);
    }

    /**
     * 处理用户职业信息
     * @param req   客户创建请求
     * @return  客户工作信息
     */
    @Override
    public CustomerWorkInfo createCustomerWorkInfo(CustomerCreateReq req) {
        final CustomerWorkInfo newWorkInfo = modelMapper.map(req, CustomerWorkInfo.class);
        customerWorkInfoRepo.saveByHints(newWorkInfo, new Hints<CustomerWorkInfo>().ignoreNullValue(true));
        snapshotService.addAfterWorkInfo(newWorkInfo);
        return newWorkInfo;
    }

}
