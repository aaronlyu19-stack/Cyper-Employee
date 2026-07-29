package cn.caijiajia.user.xd.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.xd.XdUserSmsRecordQueryReq;
import cn.caijiajia.user.common.xd.XdUserSmsRecordResp;
import cn.caijiajia.user.utils.StrUtils;
import cn.caijiajia.user.xd.dao.XdUserSmsRecordDao;
import cn.caijiajia.user.xd.domain.XdUserSmsRecord;
import com.alibaba.excel.util.StringUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务类，用于处理用户短信记录的相关操作。
 */
@Service
@RequiredArgsConstructor
public class XdUserSmsRecordService {
    private final XdUserSmsRecordDao xdUserSmsRecordDao;

    /**
     * 根据用户ID和查询条件查询用户短信记录。
     *
     * @param uid 用户ID
     * @param req 查询条件，包含页码、每页大小、模板代码等信息
     * @return 分页响应对象，包含用户短信记录列表、总页数、当前页码、每页大小、总记录数
     */
    public PagingResp<XdUserSmsRecordResp> queryUserSmsRecords(String uid, XdUserSmsRecordQueryReq req) {
        try {
            Page<XdUserSmsRecord> page = PageMethod.startPage(req.getPageNum(), req.getPageSize());
            Condition<XdUserSmsRecord> condition = new Condition<>(XdUserSmsRecord.class);
            if (StringUtils.isNotBlank(uid)) {
                condition.and().andEqual(XdUserSmsRecord::getUid, uid);
            }
            if (StringUtils.isNotBlank(req.getTemplateCode())) {
                condition.and().andEqual(XdUserSmsRecord::getTemplateCode, req.getTemplateCode());
            }

            Hints<XdUserSmsRecord> hints = new Hints<>();
            hints.addSort(XdUserSmsRecord::getSentAt, Direction.DESC);
            List<XdUserSmsRecord> entities = xdUserSmsRecordDao.findAllByConditionHints(condition, hints);

            List<XdUserSmsRecordResp> entitiesResp = new ArrayList<>();
            for (XdUserSmsRecord entity : entities) {
                XdUserSmsRecordResp entityResp = new XdUserSmsRecordResp();
                entityResp.setId(entity.getId());
                entityResp.setUid(entity.getUid());
                entityResp.setMobile(StrUtils.getSafeMobile(entity.getMobile()));
                entityResp.setTemplateCode(entity.getTemplateCode());
                entityResp.setContent(entity.getContent());
                entityResp.setSentStatus(entity.getSentStatus());
                entityResp.setTouchStatus(entity.getTouchStatus());
                entityResp.setSentAt(entity.getSentAt());
                entityResp.setCreatedAt(entity.getCreatedAt());
                entityResp.setUpdatedAt(entity.getUpdatedAt());
                entitiesResp.add(entityResp);
            }

            PagingResp<XdUserSmsRecordResp> pageResp = new PagingResp<>();
            pageResp.setPageSize(page.getPageSize());
            pageResp.setPageNum(page.getPageNum());
            pageResp.setTotalPage(page.getPages());
            pageResp.setList(entitiesResp);
            pageResp.setTotalCount(page.getTotal());
            return pageResp;
        } finally {
            PageMethod.clearPage();
        }
    }
}
