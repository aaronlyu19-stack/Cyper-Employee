package cn.caijiajia.fundcore.bo.bizFlow;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BizInfoRecord {
    private String bizKey;
    private String bizSerial;
    private String status;
    private List<BizInfoNodeRecord> nodes;
}
