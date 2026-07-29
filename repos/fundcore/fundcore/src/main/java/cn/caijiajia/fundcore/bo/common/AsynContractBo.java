package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.FileDownLoadBo;
import lombok.*;

import java.util.List;
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsynContractBo {
    private LendForm lendForm;
    private List<String> contractName;
    private String bank;
    private String bizSerialKey;

    private Integer mqSize;

    private List<FileDownLoadBo> fileDownLoadBos;

}
