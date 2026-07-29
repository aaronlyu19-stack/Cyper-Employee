1.此模块写集成单元测试
2.数据库不实用内存数据库，使用dev数据库,hibernate默认禁用create table
3.本地测试方便 不测试分库分表，使用默认表
4.所有外部服务依赖全部mock，包括基础配置。
5.集成单元测试，打包不依赖，提升打包的速度
6.本地集成测试
7.application-local本地测试禁用基础架构的各种组件，包括（RemotePollingService），避免测试失败