package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 文件传输信息
 *
 * @Author wangjingyuan
 * @Date 2019-05-29 19:28
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferBo implements IBankAware {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 生成的文件内容-逐行
     */
    private List<String> fileContent = new ArrayList<>();

    /**
     * 文件传输节点
     */
    private FileTransferNode first;

    /**
     * 当前页码，从1开始
     */
    private int curPage;
    /**
     * 重试页数
     */
    private int retryPage;

    /**  以下内容为文件分析所需，如不执行分析则不需要填写 **/

    /**
     * 文件处理类型
     */
    private FileGenTypeEnum fileGenType;

    /**
     * 生成文件名
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String contentType;

    /**  以下内容为文件合并所需，如不执行合并则不需要填写 **/

    /**
     * 生成文件的BsKey
     */
    private String fgBsKey;

    /**
     * 生成文件的BizSerial列表
     */
    private List<String> fgBizSerials;

    /**
     * 各文件流生成的子文件列表
     */
    private List<String> subFileNames;

    private Date execDate;

    private String dateStr;

    private Map<String, String> filePath = Maps.newHashMap();

    private String ext;

    private String assetId;

    /**
     * 组装文件内容后生成的文件名
     */
    private String generatedFilename;

    /**
     * 在S3上合并文件之后，生成的文件的文件名
     */
    private String afterMergedFilename;

    private String bizSerial;

    /**
     * 文件中金额总额
     */
    private BigDecimal totalAmount;

    /**
     * 文件中正文行数，除文件头尾
     */
    private int contentLineNum;

    /**
     * 订单列表
     */
    private List<String> orderList;
    /**
     * 字符串
     *
     * @return
     */
    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
