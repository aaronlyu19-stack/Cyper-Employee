package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.ClsSubLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTermExtLog;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTermLog;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SubLogContext {

    private ClsSubLoanLog clsSubLoanLog;

    private List<ClsSubTermLog> subTermLogs;

    private List<ClsSubTermExtLog> subTermExtLogList;
}
