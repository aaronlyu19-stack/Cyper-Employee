package cn.caijiajia.accountingoperation.common.bo.workorder;

import lombok.*;

/**
 * date 2019/8/22
 * time 下午1:46
 *
 * @author lilongsheng
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttachmentBo {

    /*
     *
     * [{"fileId":"171db732-d8d5-4f0a-9324-f5390534dc8e",
     * "fileName":"H20191017-19失败明细.xls",
     * "url":"/manual-voucher/attachment/171db732-d8d5-4f0a-9324-f5390534dc8e"}]
     *
     * */

    /**
     * 文件名字
     */
    private String fileName;

    /**
     * 文件id
     */
    private String fileId;

    /**
     * 下载地址
     */
    private String url;
}
