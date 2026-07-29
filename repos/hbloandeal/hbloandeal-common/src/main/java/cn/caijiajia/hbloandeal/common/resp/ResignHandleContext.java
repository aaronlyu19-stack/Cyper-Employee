package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/6/30 2:24 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignHandleContext {

    private ResignEntryHandleReq resignEntryHandleReq;

    private ResignEntryHandleResp resignEntryHandleResp;

}
