package cn.caijiajia.user.zhx.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.user.common.zhx.ZhxUserInitReq;
import cn.caijiajia.user.common.zhx.ZhxUserRegistryResp;
import cn.caijiajia.user.zhx.dao.ZhxUserRegistryDao;
import cn.caijiajia.user.zhx.domain.ZhxUserRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 服务类，用于处理用户注册相关的逻辑。
 */
@Service
@RequiredArgsConstructor
public class ZhxUserRegistryService {
    /**
     * 用户注册数据访问对象。
     * @see ZhxUserRegistryDao
     */
    private final ZhxUserRegistryDao zhxUserRegistryDao;

    /**
     * 初始化用户注册信息。
     * @param req 用户初始化请求对象，包含手机号和UID等信息。
     * @return 用户注册响应对象，包含用户注册信息。
     */
    public ZhxUserRegistryResp init(ZhxUserInitReq req) {
        ZhxUserRegistryResp resp = new ZhxUserRegistryResp();

        // 根据手机号查询
        ZhxUserRegistry userByMobile = zhxUserRegistryDao.findLatestCreatedByMobile(req.getMobile());
        // UID 冲突
        if (userByMobile != null && !req.getUid().equals(userByMobile.getUid())) {
            throw new CjjServerException(422, "手机号和uid不匹配");
        }
        // UID 一致
        if (userByMobile != null && req.getUid().equals(userByMobile.getUid())) {
            BeanUtils.copyProperties(userByMobile, resp);
            return resp;
        }

        // 根据UID查询
        ZhxUserRegistry userByUid = zhxUserRegistryDao.findByUid(req.getUid());

        // 手机号冲突
        if (userByUid != null && !req.getMobile().equals(userByUid.getMobile())) {
            throw new CjjServerException(422, "手机号和uid不匹配");
        }
        // 手机号一致
        if (userByUid != null && req.getMobile().equals(userByUid.getMobile())) {
            BeanUtils.copyProperties(userByUid, resp);
            return resp;
        }

        // 不存在，创建。
        ZhxUserRegistry userRegistryNew = new ZhxUserRegistry();
        userRegistryNew.setMobile(req.getMobile());
        userRegistryNew.setUid(req.getUid());
        userRegistryNew.setMobileMd5(DigestUtils.md5Hex(req.getMobile()));
        userRegistryNew.setCreatedAt(new Date());
        userRegistryNew.setUpdatedAt(new Date());
        zhxUserRegistryDao.save(userRegistryNew);

        BeanUtils.copyProperties(userRegistryNew, resp);
        return resp;
    }
}