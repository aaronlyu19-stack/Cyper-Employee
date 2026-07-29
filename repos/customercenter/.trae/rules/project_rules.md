## maven profiles，务必使用下面的 profile

-   arch-v2
-   nexus
-   jdk17
-   sit
-   sit-sub

## 单测说明

-   单测目录：src/test/java
-   单测务必要继承的类：BaseMockTest
-   单测所使用的 mock 数据要单独放在 resources/mockData 目录下
-   单测使用的工具是 Mockito
-   新增单元测试时不允许修改源文件，如果你觉得源文件有 bug，请提示我哪里出了问题，不要擅自修改
-   单测要覆盖类的所有方法，包括异常情况
-   单测的代码要尽量做到方法复用，不要写很多重复的代码

## springboot profile

-   local 本地运行
-   sit 测试环境运行
