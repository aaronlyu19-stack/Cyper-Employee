package cn.caijiajia.user.zhx.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordQueryReq;
import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordResp;
import cn.caijiajia.user.zhx.dao.ZhxUserSmsRecordDao;
import cn.caijiajia.user.zhx.domain.ZhxUserSmsRecord;
import cn.caijiajia.user.utils.StrUtils;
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
public class ZhxUserSmsRecordService {
    private final ZhxUserSmsRecordDao zhxUserSmsRecordDao;

    /**
     * 根据用户ID和查询条件查询用户短信记录。
     *
     * @param uid 用户ID
     * @param req 查询条件，包含页码、每页大小、模板代码等信息
     * @return 分页响应对象，包含用户短信记录列表、总页数、当前页码、每页大小、总记录数
     */
    public PagingResp<ZhxUserSmsRecordResp> queryUserSmsRecords(String uid, ZhxUserSmsRecordQueryReq req) {
        try {
            Page<ZhxUserSmsRecord> page = PageMethod.startPage(req.getPageNum(), req.getPageSize());
            Condition<ZhxUserSmsRecord> condition = new Condition<>(ZhxUserSmsRecord.class);
            if (StringUtils.isNotBlank(uid)) {
                condition.and().andEqual(ZhxUserSmsRecord::getUid, uid);
            }
            if (StringUtils.isNotBlank(req.getTemplateCode())) {
                condition.and().andEqual(ZhxUserSmsRecord::getTemplateCode, req.getTemplateCode());
            }

            Hints<ZhxUserSmsRecord> hints = new Hints<>();
            hints.addSort(ZhxUserSmsRecord::getSentAt, Direction.DESC);
            List<ZhxUserSmsRecord> entities = zhxUserSmsRecordDao.findAllByConditionHints(condition, hints);

            List<ZhxUserSmsRecordResp> entitiesResp = new ArrayList<>();
            for (ZhxUserSmsRecord entity : entities) {
                ZhxUserSmsRecordResp entityResp = new ZhxUserSmsRecordResp();
                entityResp.setUid(entity.getUid());
                entityResp.setMobile(StrUtils.getSafeMobile(entity.getMobile()));
                entityResp.setTemplateCode(entity.getTemplateCode());
                entityResp.setContent(entity.getContent());
                entityResp.setSentStatus(entity.getSentStatus());
                entityResp.setTouchStatus(entity.getTouchStatus());
                entityResp.setSentAt(entity.getSentAt());
                entitiesResp.add(entityResp);
            }

            PagingResp<ZhxUserSmsRecordResp> pageResp = new PagingResp<>();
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
