package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议签约 重签约resp
 *
 * @author hh～～
 * @date 2022/6/30 1:55 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignEntryHandleResp {

    private Boolean showEntry;

    private String currentSignChanel;

    private ResignButtonInfo resignButtonInfo;

    private String sceneCode;

    private String subSceneCode;

}
