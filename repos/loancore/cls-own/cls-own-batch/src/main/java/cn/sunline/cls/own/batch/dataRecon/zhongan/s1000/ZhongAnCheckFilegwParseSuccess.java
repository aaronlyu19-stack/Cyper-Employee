package cn.sunline.cls.own.batch.dataRecon.zhongan.s1000;

import cn.sunline.cls.own.batch.dataRecon.common.CheckFilegwParseSuccess;
import cn.sunline.cls.param.enums.FileReconEnum;

/**
 * @program: cls-parent
 * @description:
 * @author: Mr.Wang
 * @create: 2021-07-29 14:04
 **/
public class ZhongAnCheckFilegwParseSuccess extends CheckFilegwParseSuccess {

    @Override
    public String getReconSource(){
        return FileReconEnum.ZHONGANFENRUN.getInterfaceId();
    }
}
