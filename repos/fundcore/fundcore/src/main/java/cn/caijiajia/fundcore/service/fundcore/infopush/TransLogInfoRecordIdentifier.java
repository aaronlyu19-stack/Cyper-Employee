package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.domain.TransLog;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransLogInfoRecordIdentifier implements InfoPushRecordIdentifier {
    private String bizSerial;

    public TransLogInfoRecordIdentifier(TransLog transLog){
        bizSerial=transLog.getBizSerial();
    }


    @Override
    public String serial() {
        return bizSerial;
    }
}
