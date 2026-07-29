/*
import { formatTrackData } from '@/utils/trackPlatTool';

// 还款6.1 埋点数据：原始数据
const originData = [
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edncelkez4lc.jpg',
      'https://static.huanbeipic.com/usertracking/edncggrwmo75.PNG',
    ],
    events: [
      {
        eventId: 619,
        eventKey: '0ed17405-a859-4267-90a0-dc420a1162ed',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edncqn3ikagx.PNGjpg',
        eventName: '借还记录_还款记录页_借还icon_元素曝光',
        eventNameContent: '借还icon',
        eventType: 'elementShow',
        id: 619,
        properties: [],
        status: 0,
      },
      {
        eventId: 620,
        eventKey: 'b7419227-3ad0-4750-a87f-7823e9c2fe86',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edncyztmhla8.PNGjpg',
        eventName: '借还记录_还款记录页_还享花icon_元素曝光',
        eventNameContent: '还享花icon',
        eventType: 'elementShow',
        id: 620,
        properties: [],
        status: 0,
      },
      {
        eventId: 621,
        eventKey: 'e7ca36b3-dbb3-418a-9d28-a2d1264439cc',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednd2xrorgg0.PNGjpg',
        eventName: '借还记录_还款记录页_还款结果原因提示图标_元素曝光',
        eventNameContent: '还款结果原因提示图标',
        eventType: 'elementShow',
        id: 621,
        properties: [],
        status: 0,
      },
      {
        eventId: 622,
        eventKey: 'f81d9b3b-29d2-4cfb-a4d0-27ab867d05a9',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednddap316v5.PNGjpg',
        eventName: '借还记录_还款记录页_还款结果原因提示图标_元素点击',
        eventNameContent: '还款结果原因提示图标',
        eventType: 'elementClick',
        id: 622,
        properties: [],
        status: 0,
      },
      {
        eventId: 623,
        eventKey: 'ea63c477-8d72-4c78-857f-9f4ec780ab38',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edndiudmtcsh.PNGjpg',
        eventName: '借还记录_还款记录页_还款详情入口_元素点击',
        eventNameContent: '还款详情入口',
        eventType: 'elementClick',
        id: 623,
        properties: [],
        status: 0,
      },
      {
        eventId: 624,
        eventKey: '06b7c716-69e7-4897-801a-a507c81f5c31',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edndqdtdlog1.PNGjpg',
        eventName: '借还记录_还款记录页_还款记录_客服入口_元素曝光',
        eventNameContent: '还款记录_客服入口',
        eventType: 'elementShow',
        id: 624,
        properties: [],
        status: 0,
      },
      {
        eventId: 625,
        eventKey: 'd947c674-7cfd-4fd3-8729-065e3358c478',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edndyhxk4irk.PNGjpg',
        eventName: '借还记录_还款记录页_还款记录_客服入口_元素点击',
        eventNameContent: '还款记录_客服入口',
        eventType: 'elementClick',
        id: 625,
        properties: [],
        status: 0,
      },
      {
        eventId: 626,
        eventKey: '2893e30d-4f78-4076-9383-2e2f4f26fd05',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edne194sym0w.PNGjpg',
        eventName: '借还记录_还款记录页_还款记录_借还记录入口_元素点击',
        eventNameContent: '还款记录_借还记录入口',
        eventType: 'elementClick',
        id: 626,
        properties: [],
        status: 0,
      },
      {
        eventId: 627,
        eventKey: '7943677e-af2e-4381-a082-b32ee091f792',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edne757im1og.jpg',
        eventName: '借还记录_还款记录页_还款结果原因弹窗_元素曝光',
        eventNameContent: '还款结果原因弹窗',
        eventType: 'elementShow',
        id: 627,
        properties: [],
        status: 0,
      },
    ],
    pageId: 146,
    pageKey: '借还记录_还款记录页',
    pageName: '借还记录_还款记录页',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmzvi3fhbls.jpg',
      'https://static.huanbeipic.com/usertracking/edmzzahfvxts.jpg',
      'https://static.huanbeipic.com/usertracking/edn00rn43if5.jpg',
      'https://static.huanbeipic.com/usertracking/edn088for0n5.jpg',
      'https://static.huanbeipic.com/usertracking/edn26scfwkqo.jpg',
      'https://static.huanbeipic.com/usertracking/edn3xu10hz40.jpg',
      'https://static.huanbeipic.com/usertracking/edn45ueci5fl.jpg',
      'https://static.huanbeipic.com/usertracking/edn7ytu3xqm9.png',
      'https://static.huanbeipic.com/usertracking/edn86alkn1mo.png',
      'https://static.huanbeipic.com/usertracking/edochbw9ombl.jpg',
    ],
    events: [
      {
        eventId: 616,
        eventKey: '80b7ec0f-8d4b-4d9c-b41c-50170fcb1a2d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edn50aqk50xt.png',
        eventName: '借还详情页V2_日历权限获取弹窗_元素曝光',
        eventNameContent: '日历权限获取弹窗',
        eventType: 'elementShow',
        id: 616,
        properties: [
          {
            createdAt: '2023-08-31 09:40:53',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '设备平台，iOS 为 i，Android 为 a',
            propertyId: 42,
            propertyKey: 'devicePlatform',
            propertyName: '设备平台',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:42:24',
          },
        ],
        status: 0,
      },
      {
        eventId: 617,
        eventKey: 'a444f961-1729-4daa-a8be-fe2f32154a67',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edn5c0ownytd.png',
        eventName: '借还详情页V2_日历权限获取_取消按钮_元素点击',
        eventNameContent: '日历权限获取_取消按钮',
        eventType: 'elementClick',
        id: 617,
        properties: [
          {
            createdAt: '2023-08-31 09:40:53',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '设备平台，iOS 为 i，Android 为 a',
            propertyId: 42,
            propertyKey: 'devicePlatform',
            propertyName: '设备平台',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:42:24',
          },
        ],
        status: 0,
      },
      {
        eventId: 618,
        eventKey: '905f49dd-7683-49d9-a5a8-6107a3fd6b37',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edn5mgfatjwg.png',
        eventName: '借还详情页V2_日历权限获取_去设置按钮_元素点击',
        eventNameContent: '日历权限获取_去设置按钮',
        eventType: 'elementClick',
        id: 618,
        properties: [
          {
            createdAt: '2023-08-31 09:40:53',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '设备平台，iOS 为 i，Android 为 a',
            propertyId: 42,
            propertyKey: 'devicePlatform',
            propertyName: '设备平台',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:42:24',
          },
        ],
        status: 0,
      },
      {
        eventId: 656,
        eventKey: '31630c58-44ee-4953-97e3-1aaab2990018',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednkv4fe5qm8.jpg',
        eventName: '借还详情页V2_借款明细入口_元素曝光',
        eventNameContent: '借款明细入口',
        eventType: 'elementShow',
        id: 656,
        properties: [],
        status: 0,
      },
      {
        eventId: 657,
        eventKey: '9f545160-deb0-469e-bf1d-91e5f95c1884',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednl3vnevgn5.jpg',
        eventName: '借还详情页V2_借款明细入口_元素点击',
        eventNameContent: '借款明细入口',
        eventType: 'elementClick',
        id: 657,
        properties: [],
        status: 0,
      },
      {
        eventId: 658,
        eventKey: '6096b398-7eef-46f3-9ae4-c9e656797ede',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednlbb9t8f7k.jpg',
        eventName: '借还详情页V2_还款记录tab_元素点击',
        eventNameContent: '还款记录tab',
        eventType: 'elementClick',
        id: 658,
        properties: [],
        status: 0,
      },
      {
        eventId: 659,
        eventKey: '58d482cc-a4fc-4696-bb25-e719ffbc8fbc',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednw2rg7rshs.jpg',
        eventName: '借还详情页V2_还款计划tab_元素点击',
        eventNameContent: '还款计划tab',
        eventType: 'elementClick',
        id: 659,
        properties: [],
        status: 0,
      },
      {
        eventId: 660,
        eventKey: '94c7afd9-2f4c-49bb-aa86-83535f73fc93',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednw9ggt2nep.jpg',
        eventName: '借还详情页V2_返现tag_元素曝光',
        eventNameContent: '返现tag',
        eventType: 'elementShow',
        id: 660,
        properties: [],
        status: 0,
      },
      {
        eventEnums: '话术内容直接取话术',
        eventId: 661,
        eventKey: 'd5066146-36a6-4926-9372-61f09d18e155',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednwitqxi4g0.jpg',
        eventName: '借还详情页V2_返现话术_{话术内容}_元素曝光',
        eventNameContent: '返现话术_{话术内容}',
        eventType: 'elementShow',
        id: 661,
        properties: [],
        status: 0,
      },
      {
        eventDes: '每个按钮单独计算',
        eventId: 662,
        eventKey: '262b1b8e-b310-45ce-b968-f7c4f21f0685',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednwwfoijh8h.jpg',
        eventName: '借还详情页V2_还款记录详情展示按钮_元素曝光',
        eventNameContent: '还款记录详情展示按钮',
        eventType: 'elementShow',
        id: 662,
        properties: [],
        status: 0,
      },
      {
        eventId: 663,
        eventKey: 'dfc2478a-7ec7-4524-9bfc-ded24f240e6e',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednymsexn7r4.jpg',
        eventName: '借还详情页V2_还款记录详情展示按钮_元素点击',
        eventNameContent: '还款记录详情展示按钮',
        eventType: 'elementClick',
        id: 663,
        properties: [],
        status: 0,
      },
      {
        eventId: 664,
        eventKey: '67764171-f184-478c-84ef-e93b6f8c2069',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednz2ug7r9j5.jpg',
        eventName: '借还详情页V2_逾期合并还款页面_元素曝光',
        eventNameContent: '逾期合并还款页面',
        eventType: 'elementShow',
        id: 664,
        properties: [],
        status: 0,
      },
      {
        eventId: 665,
        eventKey: '22b8d438-736f-457d-9cd2-0eb211f5dd27',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednzcozay7eo.jpg',
        eventName: '借还详情页V2_逾期合并还款页面_逾期标识_元素曝光',
        eventNameContent: '逾期合并还款页面_逾期标识',
        eventType: 'elementShow',
        id: 665,
        properties: [],
        status: 0,
      },
      {
        eventDes: '每个框统计一次曝光',
        eventId: 666,
        eventKey: 'a17e3617-ad3e-4f94-beac-a444d99105c8',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo0eav9p2wx.jpg',
        eventName: '借还详情页V2_逾期合并还款_分期勾选框_元素曝光',
        eventNameContent: '逾期合并还款_分期勾选框',
        eventType: 'elementShow',
        id: 666,
        properties: [],
        status: 0,
      },
      {
        eventDes: '每个勾选框被勾选，计算一次',
        eventId: 667,
        eventKey: 'c3aea915-da9a-4bbd-9fa9-bc440baebd51',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo0unvxqsjl.jpg',
        eventName: '借还详情页V2_逾期合并还款_分期勾选框_元素点击',
        eventNameContent: '逾期合并还款_分期勾选框',
        eventType: 'elementClick',
        id: 667,
        properties: [],
        status: 0,
      },
      {
        eventId: 668,
        eventKey: '08aa6b12-dd43-4d8f-ad66-0f0fa5d52c02',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo11kam835s.jpg',
        eventName: '借还详情页V2_逾期合并还款_全选_元素点击',
        eventNameContent: '逾期合并还款_全选',
        eventType: 'elementClick',
        id: 668,
        properties: [],
        status: 0,
      },
      {
        eventId: 669,
        eventKey: 'e342cc0c-2b65-428a-8b84-9fb7cd252d23',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo1zh45p98h.jpg',
        eventName: '借还详情页V2_已还话术_元素曝光',
        eventNameContent: '已还话术',
        eventType: 'elementShow',
        id: 669,
        properties: [],
        status: 0,
      },
      {
        eventId: 670,
        eventKey: '9a6fe997-e5b8-4216-819c-495421653ad8',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo289paexog.jpg',
        eventName: '借还详情页V2_已还话术_元素点击',
        eventNameContent: '已还话术',
        eventType: 'elementClick',
        id: 670,
        properties: [],
        status: 0,
      },
      {
        eventId: 671,
        eventKey: '5fbccda8-f2ad-4a03-b500-b13296c65952',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo2c7bp6135.jpg',
        eventName: '借还详情页V2_还款返现话术_元素曝光',
        eventNameContent: '还款返现话术',
        eventType: 'elementShow',
        id: 671,
        properties: [],
        status: 0,
      },
      {
        eventId: 672,
        eventKey: '6a29f84c-82f4-48d5-a7dc-f5ed10958247',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo2hl9tcglc.jpg',
        eventName: '借还详情页V2_立即还款_元素点击',
        eventNameContent: '立即还款',
        eventType: 'elementClick',
        id: 672,
        properties: [],
        status: 0,
      },
      {
        eventId: 673,
        eventKey: 'd7e15655-5b0e-4ff7-9e09-36e60e10a6f2',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo2p30im0w1.PNGjpg',
        eventName: '借还详情页V2_还款规则_元素曝光',
        eventNameContent: '还款规则',
        eventType: 'elementShow',
        id: 673,
        properties: [],
        status: 0,
      },
      {
        eventId: 674,
        eventKey: '586c27db-009c-429b-a3f6-4b2c181d6329',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo2xfd137y8.PNGjpg',
        eventName: '借还详情页V2_还款规则_元素点击',
        eventNameContent: '还款规则',
        eventType: 'elementClick',
        id: 674,
        properties: [],
        status: 0,
      },
      {
        eventEnums: '状态明细：借款中、借款失败等',
        eventId: 675,
        eventKey: '0267103b-34e0-4992-9515-da815fd5b5a9',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo310tvmt4x.PNGjpg',
        eventName: '借还详情页V2_借还状态{状态明细}_元素曝光',
        eventNameContent: '借还状态{状态明细}',
        eventType: 'elementShow',
        id: 675,
        properties: [],
        status: 0,
      },
      {
        eventId: 676,
        eventKey: '63f79cc2-784a-41d5-b1a0-6cc86c57e9af',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo3etuqap6o.PNGjpg',
        eventName: '借还详情页V2_优惠券栏位_元素曝光',
        eventNameContent: '优惠券栏位',
        eventType: 'elementShow',
        id: 676,
        properties: [],
        status: 0,
      },
      {
        eventId: 677,
        eventKey: '7b6ee683-9588-4ee2-bae4-d4c529bcb57c',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo4gvw9eiv5.PNGjpg',
        eventName: '借还详情页V2_优惠券详情入口_元素点击',
        eventNameContent: '优惠券详情入口',
        eventType: 'elementClick',
        id: 677,
        properties: [],
        status: 0,
      },
      {
        eventId: 678,
        eventKey: 'e80270fd-7520-4afe-b6fc-d27b64577a54',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo4pk6ued4w.PNGjpg',
        eventName: '借还详情页V2_还款提醒_逾期还款提醒_元素曝光',
        eventNameContent: '还款提醒_逾期还款提醒',
        eventType: 'elementShow',
        id: 678,
        properties: [],
        status: 0,
      },
      {
        eventId: 679,
        eventKey: 'e63b5577-0f94-466f-a069-7dbe09129597',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo4wctkesjl.jpg',
        eventName: '借还详情页V2_还款提醒_未逾期还款提醒_元素曝光',
        eventNameContent: '还款提醒_未逾期还款提醒',
        eventType: 'elementShow',
        id: 679,
        properties: [],
        status: 0,
      },
      {
        eventId: 680,
        eventKey: '91563062-72f0-4c4b-84c2-9d75624d60ab',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo79y67864g.PNGjpg',
        eventName: '借还详情页V2_查看逾期影响_元素点击',
        eventNameContent: '查看逾期影响',
        eventType: 'elementClick',
        id: 680,
        properties: [],
        status: 0,
      },
      {
        eventId: 681,
        eventKey: '2dc530e2-dd00-4b94-a493-72b1f27196c6',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo7ff70woht.PNGjpg',
        eventName: '借还详情页V2_逾期还款栏位_元素曝光',
        eventNameContent: '逾期还款栏位',
        eventType: 'elementShow',
        id: 681,
        properties: [],
        status: 0,
      },
      {
        eventId: 682,
        eventKey: '7d80c632-22b4-43ba-8550-5eeaf56633e8',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo7m677avb5.jpg',
        eventName: '借还详情页V2_立即还款栏位_元素曝光',
        eventNameContent: '立即还款栏位',
        eventType: 'elementShow',
        id: 682,
        properties: [],
        status: 0,
      },
      {
        eventId: 683,
        eventKey: '403d9bc1-7eb3-46f6-a31a-bcc77de8550f',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edo7rpbhwxs0.jpg',
        eventName: '借还详情页V2_立即还款_元素点击',
        eventNameContent: '立即还款',
        eventType: 'elementClick',
        id: 683,
        properties: [],
        status: 0,
      },
      {
        eventId: 684,
        eventKey: '04aae764-bac6-4fec-accd-b4ae1ca6f68f',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edobcrgmuozk.PNGjpg',
        eventName: '借还详情页V2_去还逾期_元素点击',
        eventNameContent: '去还逾期',
        eventType: 'elementClick',
        id: 684,
        properties: [],
        status: 0,
      },
      {
        eventId: 685,
        eventKey: '23629cb1-ca01-40ce-8305-2c4da25473ff',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edobhs8uajnl.PNGjpg',
        eventName: '借还详情页V2_逾期tag展示_元素曝光',
        eventNameContent: '逾期tag展示',
        eventType: 'elementShow',
        id: 685,
        properties: [],
        status: 0,
      },
      {
        eventId: 686,
        eventKey: 'b88bc96e-9be1-4f62-8e18-c5fbbd793507',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edobnh6cejuo.jpg',
        eventName: '借还详情页V2_提前还款按钮吸底_元素曝光',
        eventNameContent: '提前还款按钮吸底',
        eventType: 'elementShow',
        id: 686,
        properties: [],
        status: 0,
      },
      {
        eventId: 687,
        eventKey: '4c0d62e0-4f39-446e-b0a9-1401d481f17f',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edobv24qypkw.jpg',
        eventName: '借还详情页V2_提前还款按钮吸底_元素点击',
        eventNameContent: '提前还款按钮吸底',
        eventType: 'elementClick',
        id: 687,
        properties: [],
        status: 0,
      },
      {
        eventId: 688,
        eventKey: 'f9505cbf-e8e3-4fb6-93a9-4d8ade780881',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edofolf9cpa8.jpg',
        eventName: '借还详情页V2_还款规则_我知道了_元素点击',
        eventNameContent: '还款规则_我知道了',
        eventType: 'elementClick',
        id: 688,
        properties: [],
        status: 0,
      },
      {
        eventId: 689,
        eventKey: 'e90f4692-accf-4a8b-8ff5-044f172c640d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edofv32bfvgg.jpg',
        eventName: '借还详情页V2_还款规则_关闭_元素点击',
        eventNameContent: '还款规则_关闭',
        eventType: 'elementClick',
        id: 689,
        properties: [],
        status: 0,
      },
      {
        eventId: 690,
        eventKey: 'e1da4f84-e2f7-4be2-acf9-1558ff257c37',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edog1tocey2p.jpg',
        eventName: '借还详情页V2_还款处理中_元素曝光',
        eventNameContent: '还款处理中',
        eventType: 'elementShow',
        id: 690,
        properties: [],
        status: 0,
      },
      {
        eventId: 691,
        eventKey: 'fee97078-2474-4061-b254-aada1f9d207c',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edogda90nrpc.jpg',
        eventName: '借还详情页V2_还款处理中按钮_元素点击',
        eventNameContent: '还款处理中按钮',
        eventType: 'elementClick',
        id: 691,
        properties: [],
        status: 0,
      },
      {
        eventDes: '安卓与ios不同，只要弹出该弹窗就记录曝光',
        eventId: 692,
        eventKey: '51353ba3-adff-4677-aeea-eb4f44075338',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edotvwegymtc.png',
        eventName: '借还详情页V2_还款日历提醒权限获取弹窗_元素曝光',
        eventNameContent: '还款日历提醒权限获取弹窗',
        eventType: 'elementShow',
        id: 692,
        properties: [
          {
            createdAt: '2023-08-31 09:40:53',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '设备平台，iOS 为 i，Android 为 a',
            propertyId: 42,
            propertyKey: 'devicePlatform',
            propertyName: '设备平台',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:42:24',
          },
        ],
        status: 0,
      },
      {
        eventId: 693,
        eventKey: 'd7b0de2d-4636-431f-94d8-aefad1104560',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edotsay6eept.jpg',
        eventName: '借还详情页V2_提前还款按钮跟随_元素曝光',
        eventNameContent: '提前还款按钮跟随',
        eventType: 'elementShow',
        id: 693,
        properties: [],
        status: 0,
      },
      {
        eventId: 694,
        eventKey: 'cd774439-9a89-4d85-8f95-d690b38844c4',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edotp50f4u0w.jpg',
        eventName: '借还详情页V2_提前还款按钮跟随_元素点击',
        eventNameContent: '提前还款按钮跟随',
        eventType: 'elementClick',
        id: 694,
        properties: [],
        status: 0,
      },
      {
        eventId: 695,
        eventKey: 'd1a7c22f-e7a6-4773-be4c-1303e64a7e0b',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edotlnb931mp.jpg',
        eventName: '借还详情页V2_还款计划折叠_元素曝光',
        eventNameContent: '还款计划折叠',
        eventType: 'elementShow',
        id: 695,
        properties: [],
        status: 0,
      },
      {
        eventId: 696,
        eventKey: 'ed52b15d-fa97-4018-aad3-1b92500e4fc7',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edoti7utqxa8.jpg',
        eventName: '借还详情页V2_还款计划展开_元素点击',
        eventNameContent: '还款计划展开',
        eventType: 'elementClick',
        id: 696,
        properties: [],
        status: 0,
      },
    ],
    pageId: 134,
    pageKey: '借还详情页V2',
    pageName: '借还详情页V2',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/ec1q2gu23pxd.PNG',
      'https://static.huanbeipic.com/usertracking/ec1q3nd3v7r4.PNG',
      'https://static.huanbeipic.com/usertracking/ec1q5e3y1og1.PNG',
      'https://static.huanbeipic.com/usertracking/ec1q70j4jxfk.jpg',
      'https://static.huanbeipic.com/usertracking/ec1qbtd9meip.jpg',
      'https://static.huanbeipic.com/usertracking/ec1qd5bxfn5s.jpg',
    ],
    events: [
      {
        eventEnums: '',
        eventId: 573,
        eventKey: 'b80f25f4-fa25-46d5-a3a9-bec96783c383',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv2qsmb8rgg.PNGjpg',
        eventName: '借还记录V2_还款方式tag_元素曝光',
        eventNameContent: '还款方式tag',
        eventType: 'elementShow',
        id: 573,
        properties: [
          {
            createdAt: '2023-08-31 09:45:44',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '页面唯一标识',
            propertyId: 53,
            propertyKey: 'pageId',
            propertyName: '页面唯一标识',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:38:26',
          },
          {
            createdAt: '2023-08-31 09:46:02',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '页面名称',
            propertyId: 54,
            propertyKey: 'pageName',
            propertyName: '页面名称',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:38:14',
          },
          {
            createdAt: '2023-08-31 09:55:20',
            dataType: 'STRING',
            enabled: 1,
            propertyDes: '用户uid信息',
            propertyId: 70,
            propertyKey: 'userId',
            propertyName: '用户uid信息',
            propertyType: 'E',
            required: 0,
            updatedAt: '2023-09-12 10:29:29',
          },
        ],
        status: 0,
      },
      {
        eventId: 574,
        eventKey: 'f7042b92-04e4-4aae-b90e-d02b9470ceba',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv2wukgb280.PNGjpg',
        eventName: '借还记录V2_返现话术_元素曝光',
        eventNameContent: '返现话术',
        eventType: 'elementShow',
        id: 574,
        properties: [],
        status: 0,
      },
      {
        eventId: 575,
        eventKey: '1a87962d-d8b5-4fc4-b99c-44e97131e934',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv3176t40e9.jpg',
        eventName: '借还记录V2_支付明细_元素曝光',
        eventNameContent: '支付明细',
        eventType: 'elementShow',
        id: 575,
        properties: [],
        status: 0,
      },
      {
        eventId: 576,
        eventKey: 'ea5eac97-369f-419f-a6a2-722ce80f734c',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv35tmxj6dd.jpg',
        eventName: '借还记录V2_支付明细_元素点击',
        eventNameContent: '支付明细',
        eventType: 'elementClick',
        id: 576,
        properties: [],
        status: 0,
      },
    ],
    pageId: 7,
    pageKey: 'loanTradeRecordsV2',
    pageName: '借还记录V2',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/ecv4ulnrmfpd.jpg',
      'https://static.huanbeipic.com/usertracking/ecv4wn8fylfk.jpg',
      'https://static.huanbeipic.com/usertracking/ecv4xvfp9szk.jpg',
      'https://static.huanbeipic.com/usertracking/ecv4zauo1535.jpg',
      'https://static.huanbeipic.com/usertracking/ecv513u8xmgx.jpg',
      'https://static.huanbeipic.com/usertracking/ecv56pxd76yo.jpg',
      'https://static.huanbeipic.com/usertracking/ecv58v8w1udd.jpg',
      'https://static.huanbeipic.com/usertracking/ecv59sqh1m9s.jpg',
      'https://static.huanbeipic.com/usertracking/edmhsyuopddt.jpg',
    ],
    events: [
      {
        eventId: 579,
        eventKey: '1fa32092-9c06-47c0-b5e0-225c90c41844',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv67i2bhd6o.jpg',
        eventName: '我的账单_跑马灯话术_元素曝光',
        eventNameContent: '跑马灯话术',
        eventType: 'elementShow',
        id: 579,
        properties: [],
        status: 0,
      },
      {
        eventId: 580,
        eventKey: '12ba89fb-2d50-4210-98ba-9a3c61d2bf2d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv6qfj68oht.jpg',
        eventName: '我的账单_借还记录入口_元素曝光',
        eventNameContent: '借还记录入口',
        eventType: 'elementShow',
        id: 580,
        properties: [],
        status: 0,
      },
      {
        eventEnums: '直接记录话术明细值：如：系统自动扣款',
        eventId: 581,
        eventKey: 'bcd7fe35-0190-42d0-9af6-b2a71cf03cb3',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv7ia0p845c.jpg',
        eventName: '我的账单_绑卡栏位话术_{话术明细}_元素曝光',
        eventNameContent: '绑卡栏位话术_{话术明细}',
        eventType: 'elementShow',
        id: 581,
        properties: [],
        status: 0,
      },
      {
        eventEnums: '明细值：本月、下月、全部账单，分别埋点',
        eventId: 582,
        eventKey: '0bb858aa-bf0b-447a-ab23-c5c3f3120480',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecvazddt38qo.jpg',
        eventName: '我的账单_{账单筛选}_元素点击',
        eventNameContent: '{账单筛选}',
        eventType: 'elementClick',
        id: 582,
        properties: [],
        status: 0,
      },
      {
        eventId: 583,
        eventKey: '97517781-8334-43cd-a83f-89f029e98f31',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecwbe9rmr11d.jpg',
        eventName: '我的账单_还款计划入口_元素曝光',
        eventNameContent: '还款计划入口',
        eventType: 'elementShow',
        id: 583,
        properties: [],
        status: 0,
      },
      {
        eventId: 584,
        eventKey: '883a5236-b60d-49ba-94b7-44be1641b444',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkt2dkjwwlc.jpg',
        eventName: '我的账单_逾期tag展示_元素曝光',
        eventNameContent: '逾期tag展示',
        eventType: 'elementShow',
        id: 584,
        properties: [],
        status: 0,
      },
      {
        eventId: 585,
        eventKey: '376bd038-3b2a-4408-9600-58b43e760b3f',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edktejtglhj4.jpg',
        eventName: '我的账单_协商还款标志_元素曝光',
        eventNameContent: '协商还款标志',
        eventType: 'elementShow',
        id: 585,
        properties: [],
        status: 0,
      },
      {
        eventId: 586,
        eventKey: 'd2d4bf42-0e98-4bb4-ad9f-2be1d137eb12',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edktsn6o4av4.jpg',
        eventName: '我的账单_还款指南展示_元素曝光',
        eventNameContent: '还款指南展示',
        eventType: 'elementShow',
        id: 586,
        properties: [],
        status: 0,
      },
      {
        eventId: 587,
        eventKey: 'e22085ff-eae1-42dd-9f60-36e94ac786e9',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edku49v3fw8x.jpg',
        eventName: '我的账单_还款指南_元素点击',
        eventNameContent: '还款指南',
        eventType: 'elementClick',
        id: 587,
        properties: [],
        status: 0,
      },
      {
        eventId: 588,
        eventKey: '4355c0af-c593-4ef9-a9f2-7db654ba2ef4',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkuhhfhi9z4.jpg',
        eventName: '我的账单_已还话术_元素曝光',
        eventNameContent: '已还话术',
        eventType: 'elementShow',
        id: 588,
        properties: [],
        status: 0,
      },
      {
        eventId: 589,
        eventKey: 'b77a9c00-20d1-4ccb-bc8c-58ce2efe4482',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkuomyymlfl.jpg',
        eventName: '我的账单_返现话术_元素曝光',
        eventNameContent: '返现话术',
        eventType: 'elementShow',
        id: 589,
        properties: [],
        status: 0,
      },
      {
        eventDes: '一个按钮计算一次埋点数据',
        eventId: 590,
        eventKey: '0be0a8e6-a08b-416d-ab27-4f4f3277bce7',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkuu93gu4u9.jpg',
        eventName: '我的账单_被置灰还款按钮_元素曝光',
        eventNameContent: '被置灰还款按钮',
        eventType: 'elementShow',
        id: 590,
        properties: [],
        status: 0,
      },
      {
        eventId: 591,
        eventKey: '734b9ecd-fd7e-4922-af5f-30b742d1797e',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkv47bgmbk1.jpg',
        eventName: '我的账单_被置灰还款按钮_元素点击',
        eventNameContent: '被置灰还款按钮',
        eventType: 'elementClick',
        id: 591,
        properties: [],
        status: 0,
      },
      {
        eventDes: '未被置灰的还款按钮，一个按钮计一次曝光',
        eventId: 592,
        eventKey: '1e79b590-a15b-4630-84e6-29ef11119831',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkvtbzoqxhc.jpg',
        eventName: '我的账单_未被置灰还款按钮_元素曝光',
        eventNameContent: '未被置灰还款按钮',
        eventType: 'elementShow',
        id: 592,
        properties: [],
        status: 0,
      },
      {
        eventDes: '',
        eventId: 593,
        eventKey: '446fdbd5-26f8-49cb-9e08-2300ae480e47',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkw197jcwsg.jpg',
        eventName: '我的账单_未被置灰还款按钮_元素点击',
        eventNameContent: '未被置灰还款按钮',
        eventType: 'elementClick',
        id: 593,
        properties: [],
        status: 0,
      },
      {
        eventId: 594,
        eventKey: 'f05a6fbf-8141-467b-b454-e215e486464e',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkwuu98sjy8.jpg',
        eventName: '我的账单_借还记录入口_元素点击',
        eventNameContent: '借还记录入口',
        eventType: 'elementClick',
        id: 594,
        properties: [],
        status: 0,
      },
      {
        eventDes: '点击小叉，关闭跑马灯话术的动作',
        eventId: 595,
        eventKey: '6d0330c9-6aec-4fc1-b340-8c4fb6a74fe6',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edkx1wk6neo1.jpg',
        eventName: '我的账单_跑马灯话术关闭_元素点击',
        eventNameContent: '跑马灯话术关闭',
        eventType: 'elementClick',
        id: 595,
        properties: [],
        status: 0,
      },
      {
        eventDes: '直接记录话术明细值：如：系统自动扣款',
        eventEnums: '',
        eventId: 596,
        eventKey: '1845da65-c9da-4f96-a18e-ff6380548bd3',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edl1fq00ju9s.jpg',
        eventName: '我的账单_绑卡栏位话术_{话术明细}_元素点击',
        eventNameContent: '绑卡栏位话术_{话术明细}',
        eventType: 'elementClick',
        id: 596,
        properties: [],
        status: 0,
      },
      {
        eventEnums: '明细值：本月、下月、全部账单，分别埋点',
        eventId: 597,
        eventKey: 'ea25ba3d-e927-45b1-8430-7ba7cbcef5d0',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edl232ve1fr5.jpg',
        eventName: '我的账单_{账单筛选}_元素曝光',
        eventNameContent: '{账单筛选}',
        eventType: 'elementShow',
        id: 597,
        properties: [],
        status: 0,
      },
      {
        eventId: 598,
        eventKey: 'e31d525e-68bc-4cc7-b6db-ce6cdaaa04ab',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edl2nkfmp9tt.jpg',
        eventName: '我的账单_还款计划入口_元素点击',
        eventNameContent: '还款计划入口',
        eventType: 'elementClick',
        id: 598,
        properties: [],
        status: 0,
      },
      {
        eventId: 601,
        eventKey: '95ca4bdb-1eed-4a78-a862-a6ab79e87ec3',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmj2d0xaj29.jpg',
        eventName: '我的账单_全部账单_元素曝光',
        eventNameContent: '全部账单',
        eventType: 'elementShow',
        id: 601,
        properties: [],
        status: 0,
      },
      {
        eventId: 602,
        eventKey: 'ad8faba8-d17a-4d1e-b6e8-735b1de7c079',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmj83lszdoh.jpg',
        eventName: '我的账单_全部账单_借还记录入口_元素曝光',
        eventNameContent: '全部账单_借还记录入口',
        eventType: 'elementShow',
        id: 602,
        properties: [],
        status: 0,
      },
      {
        eventId: 603,
        eventKey: '229fe569-5bbe-4ec7-8780-81baa45d1c36',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmjg1ztw2yo.jpg',
        eventName: '我的账单_全部账单_借还记录入口_元素点击',
        eventNameContent: '全部账单_借还记录入口',
        eventType: 'elementClick',
        id: 603,
        properties: [],
        status: 0,
      },
      {
        eventId: 604,
        eventKey: '4f2c0393-a26c-4eb5-95a0-af407201362a',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmjne7l8rup.jpg',
        eventName: '我的账单_全部账单_客服入口_元素曝光',
        eventNameContent: '全部账单_客服入口',
        eventType: 'elementShow',
        id: 604,
        properties: [],
        status: 0,
      },
      {
        eventId: 605,
        eventKey: 'cdff215b-71d7-484d-b560-3b503edca5e4',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmjtqzkg8ow.jpg',
        eventName: '我的账单_全部账单_逾期标志_元素曝光',
        eventNameContent: '全部账单_逾期标志',
        eventType: 'elementShow',
        id: 605,
        properties: [],
        status: 0,
      },
      {
        eventId: 606,
        eventKey: '25e68b05-5631-4af6-9453-91d6988a80c7',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edml05hwlhj4.jpg',
        eventName: '我的账单_全部账单_月账单明细_元素点击',
        eventNameContent: '全部账单_月账单明细',
        eventType: 'elementClick',
        id: 606,
        properties: [],
        status: 0,
      },
      {
        eventId: 607,
        eventKey: 'f80e9a19-984a-4899-b185-5475ac504d82',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmlm2qtmg3k.jpg',
        eventName: '我的账单_客服入口_元素曝光',
        eventNameContent: '客服入口',
        eventType: 'elementShow',
        id: 607,
        properties: [],
        status: 0,
      },
      {
        eventId: 608,
        eventKey: '01a31d69-8bb2-49b3-be53-dbebef99d257',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmlray87myp.jpg',
        eventName: '我的账单_客服入口_元素点击',
        eventNameContent: '客服入口',
        eventType: 'elementClick',
        id: 608,
        properties: [],
        status: 0,
      },
      {
        eventId: 609,
        eventKey: '06f3154e-70d6-43f7-b696-804b64aeb60b',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmm0wvnzd35.jpg',
        eventName: '我的账单_全部账单_客服入口_元素曝光',
        eventNameContent: '全部账单_客服入口',
        eventType: 'elementShow',
        id: 609,
        properties: [],
        status: 0,
      },
      {
        eventId: 610,
        eventKey: 'e7d7d7bc-90e6-4392-8eee-8f47b5f031d5',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmm5b1ij3sw.jpg',
        eventName: '我的账单_不支持还款原因弹窗_元素曝光',
        eventNameContent: '不支持还款原因弹窗',
        eventType: 'elementShow',
        id: 610,
        properties: [],
        status: 0,
      },
      {
        eventId: 611,
        eventKey: 'c051dfb8-4cca-4c1a-a050-a98825903acb',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmmdnfeyg3k.jpg',
        eventName: '我的账单_全部账单_月账单明细_元素曝光',
        eventNameContent: '全部账单_月账单明细',
        eventType: 'elementShow',
        id: 611,
        properties: [],
        status: 0,
      },
      {
        eventId: 612,
        eventKey: 'ad849bb3-21de-4697-b517-50cbeaa9175d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmn9nvugz5s.jpg',
        eventName: '我的账单_全部账单_月账单明细_逾期标志_元素曝光',
        eventNameContent: '全部账单_月账单明细_逾期标志',
        eventType: 'elementShow',
        id: 612,
        properties: [],
        status: 0,
      },
      {
        eventId: 613,
        eventKey: '5e10b338-976f-4aa1-ae0f-42e61e930059',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmmy1q0efwh.jpg',
        eventName: '我的账单_全部账单_月账单明细_灵活还款_元素曝光',
        eventNameContent: '全部账单_月账单明细_灵活还款',
        eventType: 'elementShow',
        id: 613,
        properties: [],
        status: 0,
      },
      {
        eventId: 614,
        eventKey: '9d63ac91-e805-498d-b400-bbec7dc564a3',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmnfrr2q680.jpg',
        eventName: '我的账单_全部账单_月账单明细_借款详情_元素点击',
        eventNameContent: '全部账单_月账单明细_借款详情',
        eventType: 'elementClick',
        id: 614,
        properties: [],
        status: 0,
      },
      {
        eventId: 615,
        eventKey: '70208544-cb2b-4ecc-a18f-e07a7d3fb5b7',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edmnopam6rr5.jpg',
        eventName: '我的账单_全部账单_月账单明细_还享花账单详情_元素点击',
        eventNameContent: '全部账单_月账单明细_还享花账单详情',
        eventType: 'elementClick',
        id: 615,
        properties: [],
        status: 0,
      },
    ],
    pageId: 87,
    pageKey: 'repayment_index',
    pageName: '我的账单',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edoigx2u4j5t.jpg',
      'https://static.huanbeipic.com/usertracking/edoii9p2zfnl.jpg',
    ],
    events: [
      {
        eventId: 697,
        eventKey: '3557b470-ebbf-418c-a78e-578ebd27738d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edon8jk2o7wh.jpg',
        eventName: '借还记录_还款记录tab_元素点击',
        eventNameContent: '还款记录tab',
        eventType: 'elementClick',
        id: 697,
        properties: [],
        status: 0,
      },
      {
        eventId: 698,
        eventKey: 'fb611798-bc28-472d-bcdf-efa06927d55e',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edok0bm7d9fk.jpg',
        eventName: '借还记录_借款详情入口_元素点击',
        eventNameContent: '借款详情入口',
        eventType: 'elementClick',
        id: 698,
        properties: [],
        status: 0,
      },
      {
        eventId: 699,
        eventKey: '148d1d35-ecda-4b6d-9282-08a5d87fd53d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edok4i98x4ap.jpg',
        eventName: '借还记录_客服入口_元素曝光',
        eventNameContent: '客服入口',
        eventType: 'elementShow',
        id: 699,
        properties: [],
        status: 0,
      },
      {
        eventId: 700,
        eventKey: '9f577c98-d984-4125-b481-1eac2ddcf49a',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edokaozezoch.jpg',
        eventName: '借还记录_客服入口_元素点击',
        eventNameContent: '客服入口',
        eventType: 'elementClick',
        id: 700,
        properties: [],
        status: 0,
      },
      {
        eventId: 701,
        eventKey: 'a8a26b22-766f-4366-b20a-e79be339e34f',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edokelu2v75s.jpg',
        eventName: '借还记录_还享花交易明细展开_元素点击',
        eventNameContent: '还享花交易明细展开',
        eventType: 'elementClick',
        id: 701,
        properties: [],
        status: 0,
      },
      {
        eventId: 702,
        eventKey: '1002b2b3-79fa-458a-8c5b-acb5761063b7',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edoklkldwttt.jpg',
        eventName: '借还记录_还享花享优惠tag_元素曝光',
        eventNameContent: '还享花享优惠tag',
        eventType: 'elementShow',
        id: 702,
        properties: [],
        status: 0,
      },
      {
        eventId: 703,
        eventKey: 'd049f038-a1bc-4b9d-9ab5-8f098752b8d5',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edokrc802t4w.jpg',
        eventName: '借还记录_还享花交易明细入口_元素点击',
        eventNameContent: '还享花交易明细入口',
        eventType: 'elementClick',
        id: 703,
        properties: [],
        status: 0,
      },
    ],
    pageId: 135,
    pageKey: '借还记录',
    pageName: '借还记录',
  },
  {
    diagramUrls: [
      'https://lattehtml.lattebank.com/Ftl8gWfUNprAw8yU9PgAsALdzdHV',
      'https://lattehtml.lattebank.com/FgYvMMiA3MxlJCNrqNZbvCYdLBk8',
      'https://lattehtml.lattebank.com/Fg6f9T9I6y1V8pYkCgQbuXMXm2Dt',
    ],
    events: [
      {
        eventId: 577,
        eventKey: '5e0cb12d-61c1-469a-9afe-8f4eb7828e2d',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv3ct87cydc',
        eventName: '还款详情V2_API渠道logo_元素曝光',
        eventNameContent: 'API渠道logo',
        eventType: 'elementShow',
        id: 577,
        properties: [],
        status: 0,
      },
      {
        eventId: 578,
        eventKey: '220e3f90-aedd-42b8-9e06-f81853f8ceff',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ecv3qh03pcsh',
        eventName: '还款详情V2_API渠道说明_元素曝光',
        eventNameContent: 'API渠道说明',
        eventType: 'elementShow',
        id: 578,
        properties: [],
        status: 0,
      },
    ],
    pageId: 8,
    pageKey: 'repaymentInfoV2',
    pageName: '还款详情V2',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmwuzyhn4lc.jpg',
    ],
    events: [
      {
        eventId: 628,
        eventKey: 'c6f2bf0f-5ae2-4048-8583-0261cb7e6300',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednema8p0wzl.jpg',
        eventName: '全部账单_全部账单_客服入口_元素曝光',
        eventNameContent: '全部账单_客服入口',
        eventType: 'elementShow',
        id: 628,
        properties: [],
        status: 0,
      },
      {
        eventId: 629,
        eventKey: '75d816a3-077f-4b0c-a37e-478a94cf8b61',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednex12wxekh.jpg',
        eventName: '全部账单_全部账单_客服入口_元素点击',
        eventNameContent: '全部账单_客服入口',
        eventType: 'elementClick',
        id: 629,
        properties: [],
        status: 0,
      },
      {
        eventId: 630,
        eventKey: '0993f774-2462-46bc-a25f-cc2a8d8e3837',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednezzwulips.jpg',
        eventName: '全部账单_全部账单_借还记录入口_元素曝光',
        eventNameContent: '全部账单_借还记录入口',
        eventType: 'elementShow',
        id: 630,
        properties: [],
        status: 0,
      },
      {
        eventId: 631,
        eventKey: 'c0ff43b4-3817-4fdc-85bf-9c5db0e0f60e',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednf55i706ip.jpg',
        eventName: '全部账单_全部账单_借还记录入口_元素点击',
        eventNameContent: '全部账单_借还记录入口',
        eventType: 'elementClick',
        id: 631,
        properties: [],
        status: 0,
      },
      {
        eventId: 632,
        eventKey: 'ebb6994d-0371-4df7-b06c-795046ff8d5a',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednf7uwigxkw.jpg',
        eventName: '全部账单_全部账单_逾期标志_元素曝光',
        eventNameContent: '全部账单_逾期标志',
        eventType: 'elementShow',
        id: 632,
        properties: [],
        status: 0,
      },
      {
        eventId: 633,
        eventKey: '24220841-bc28-4c27-9fb9-02d3967a8158',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednfe2o50oao.jpg',
        eventName: '全部账单_全部账单_月账单明细入口_元素点击',
        eventNameContent: '全部账单_月账单明细入口',
        eventType: 'elementClick',
        id: 633,
        properties: [],
        status: 0,
      },
    ],
    pageId: 170,
    pageKey: 'Repay_All_bills',
    pageName: '全部账单',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmxhha7ad4w.jpg',
      'https://static.huanbeipic.com/usertracking/edmxkvceo5j4.jpg',
      'https://static.huanbeipic.com/usertracking/edngiqej0jy8.PNG',
    ],
    events: [
      {
        eventId: 634,
        eventKey: '1a64642e-6540-4f9f-999c-44b45db6704c',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednfpm9kuf41.jpg',
        eventName: '月账单明细_全部账单_月账单明细_灵活还款_元素曝光',
        eventNameContent: '全部账单_月账单明细_灵活还款',
        eventType: 'elementShow',
        id: 634,
        properties: [],
        status: 0,
      },
      {
        eventId: 635,
        eventKey: 'b5350ad3-0600-45c6-97f2-508c16d574ff',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednfxyu4zr41.jpg',
        eventName: '月账单明细_全部账单_月账单明细_逾期标志_元素曝光',
        eventNameContent: '全部账单_月账单明细_逾期标志',
        eventType: 'elementShow',
        id: 635,
        properties: [],
        status: 0,
      },
      {
        eventId: 636,
        eventKey: 'a6ba7575-04f3-4d55-aca2-2f681f08ac26',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edng10x5wcg0.jpg',
        eventName: '月账单明细_全部账单_月账单明细_借款详情_元素点击',
        eventNameContent: '全部账单_月账单明细_借款详情',
        eventType: 'elementClick',
        id: 636,
        properties: [],
        status: 0,
      },
      {
        eventId: 637,
        eventKey: 'caaced4b-cfb0-496c-9624-2e56432ab8e5',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edngmqntwykh.PNGjpg',
        eventName: '月账单明细_全部账单_月账单明细_还享花账单详情_元素点击',
        eventNameContent: '全部账单_月账单明细_还享花账单详情',
        eventType: 'elementClick',
        id: 637,
        properties: [],
        status: 0,
      },
    ],
    pageId: 171,
    pageKey: 'Repay_Monthly_bill',
    pageName: '月账单明细',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmy7xbq3e2p.PNG',
      'https://static.huanbeipic.com/usertracking/edmy9d0yfj0h.jpg',
    ],
    events: [
      {
        eventId: 638,
        eventKey: '2b3283c8-f0a1-4fd8-b428-6bc0321d15bc',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednh1r4h0irl.PNGjpg',
        eventName: '已使用优惠券_优惠券提示话术_元素曝光',
        eventNameContent: '优惠券提示话术',
        eventType: 'elementShow',
        id: 638,
        properties: [],
        status: 0,
      },
      {
        eventId: 639,
        eventKey: '64152986-095e-4f28-8cb6-33c497813910',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednhayujkqv4.PNGjpg',
        eventName: '已使用优惠券_客服入口_元素曝光',
        eventNameContent: '客服入口',
        eventType: 'elementShow',
        id: 639,
        properties: [],
        status: 0,
      },
      {
        eventId: 640,
        eventKey: '4c18b4b1-49f9-45c1-8d50-ce7ea36fc465',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednhdxxmvabl.PNGjpg',
        eventName: '已使用优惠券_客服入口_元素点击',
        eventNameContent: '客服入口',
        eventType: 'elementClick',
        id: 640,
        properties: [],
        status: 0,
      },
      {
        eventId: 641,
        eventKey: '8b744fc3-7393-4a07-9bd3-877260e30e04',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednhihvuxx4x.jpg',
        eventName: '已使用优惠券_优惠券详细信息_元素点击',
        eventNameContent: '优惠券详细信息',
        eventType: 'elementClick',
        id: 641,
        properties: [],
        status: 0,
      },
    ],
    pageId: 172,
    pageKey: 'Repay_Used_Coupons',
    pageName: '已使用优惠券',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmyj7jrmvi8.jpg',
      'https://static.huanbeipic.com/usertracking/edmykxo4q875.jpg',
      'https://static.huanbeipic.com/usertracking/edmym6wkj11c.jpg',
      'https://static.huanbeipic.com/usertracking/edmynpfmqbr5.PNG',
    ],
    events: [
      {
        eventId: 642,
        eventKey: '51d8e1b0-18f5-46e8-a0bc-264503207403',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednhtixzwcu8.jpg',
        eventName: '借款明细_客服入口_元素曝光',
        eventNameContent: '客服入口',
        eventType: 'elementShow',
        id: 642,
        properties: [],
        status: 0,
      },
      {
        eventId: 643,
        eventKey: 'e02aac28-5fa6-46fe-96d5-12db77d39e68',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednhyns5emtc.jpg',
        eventName: '借款明细_客服入口_元素点击',
        eventNameContent: '客服入口',
        eventType: 'elementClick',
        id: 643,
        properties: [],
        status: 0,
      },
      {
        eventId: 644,
        eventKey: '6d6bea70-5113-4788-951f-7574171f50c0',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edni298zy1oh.jpg',
        eventName: '借款明细_订单号复制_元素点击',
        eventNameContent: '订单号复制',
        eventType: 'elementClick',
        id: 644,
        properties: [],
        status: 0,
      },
      {
        eventId: 645,
        eventKey: '67eeb1ef-e746-423f-b32d-51aea6f8c83b',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednic4n5vc3k.jpg',
        eventName: '借款明细_借款用途凭证待上传_元素曝光',
        eventNameContent: '借款用途凭证待上传',
        eventType: 'elementShow',
        id: 645,
        properties: [],
        status: 0,
      },
      {
        eventId: 646,
        eventKey: '0bed34dc-ab11-402e-8399-131eaf460821',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edniivvnxfk0.jpg',
        eventName: '借款明细_借款用途凭证上传_元素点击',
        eventNameContent: '借款用途凭证上传',
        eventType: 'elementClick',
        id: 646,
        properties: [],
        status: 0,
      },
      {
        eventId: 647,
        eventKey: '25bea070-287d-4bcc-b341-eefd8b80c7ce',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednioo3n7z0h.PNGjpg',
        eventName: '借款明细_借款用途凭证已上传_元素曝光',
        eventNameContent: '借款用途凭证已上传',
        eventType: 'elementShow',
        id: 647,
        properties: [],
        status: 0,
      },
      {
        eventId: 648,
        eventKey: 'a05398d4-a154-42a3-9554-4f3bccd0fd95',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednj18bbggsh.jpg',
        eventName: '借款明细_添加还款提醒日历按钮_元素曝光',
        eventNameContent: '添加还款提醒日历按钮',
        eventType: 'elementShow',
        id: 648,
        properties: [],
        status: 0,
      },
      {
        eventId: 649,
        eventKey: '82c896b1-4c70-4049-babd-1eefb9a563dc',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednj96t87e9t.jpg',
        eventName: '借款明细_添加还款提醒日历按钮_元素点击',
        eventNameContent: '添加还款提醒日历按钮',
        eventType: 'elementClick',
        id: 649,
        properties: [],
        status: 0,
      },
      {
        eventId: 650,
        eventKey: 'b83f095b-970a-434a-a6da-3493a1996cd3',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednjdjkatfy8.jpg',
        eventName: '借款明细_联合贷说明话术_元素曝光',
        eventNameContent: '联合贷说明话术',
        eventType: 'elementShow',
        id: 650,
        properties: [],
        status: 0,
      },
      {
        eventId: 651,
        eventKey: '511b9db1-c406-4822-86f8-4d2e73c02048',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednjkoo8khz5.jpg',
        eventName: '借款明细_联合贷说明icon_元素点击',
        eventNameContent: '联合贷说明icon',
        eventType: 'elementClick',
        id: 651,
        properties: [],
        status: 0,
      },
      {
        eventId: 652,
        eventKey: 'aeee52cd-e30a-4228-a6d2-b58c7a106978',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edonidlykc1s.jpg',
        eventName: '借款明细_联合贷详情说明_元素曝光',
        eventNameContent: '联合贷详情说明',
        eventType: 'elementShow',
        id: 652,
        properties: [],
        status: 0,
      },
      {
        eventId: 704,
        eventKey: '65c029c6-cdc4-4b56-b5d3-47e517e88f30',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edoleyu3aww0.jpg',
        eventName: '借款明细_联合贷详细说明页面_我知道了_元素点击',
        eventNameContent: '联合贷详细说明页面_我知道了',
        eventType: 'elementClick',
        id: 704,
        properties: [],
        status: 0,
      },
      {
        eventId: 705,
        eventKey: 'a0632727-121d-4ea0-8b72-40201fc07e60',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/edolr7vfwidd.jpg',
        eventName: '借款明细_联合贷详细说明页面_关闭叉_元素点击',
        eventNameContent: '联合贷详细说明页面_关闭叉',
        eventType: 'elementClick',
        id: 705,
        properties: [],
        status: 0,
      },
    ],
    pageId: 173,
    pageKey: 'Repay_Loan_Details',
    pageName: '借款明细',
  },
  {
    diagramUrls: [
      'https://static.huanbeipic.com/usertracking/edmyvnntvk00.PNG',
    ],
    events: [
      {
        eventId: 653,
        eventKey: 'e2c171db-78f9-43c8-add6-3812e41c1473',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednk1ocnggsg.PNGjpg',
        eventName: '逾期影响_客服入口_元素曝光',
        eventNameContent: '客服入口',
        eventType: 'elementShow',
        id: 653,
        properties: [],
        status: 0,
      },
      {
        eventId: 654,
        eventKey: 'c750e49f-91a6-4a3f-a324-bd61f48336fa',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednk5lnoo16o.PNGjpg',
        eventName: '逾期影响_客服入口_元素点击',
        eventNameContent: '客服入口',
        eventType: 'elementClick',
        id: 654,
        properties: [],
        status: 0,
      },
      {
        eventId: 655,
        eventKey: 'dd58cbbd-d34b-49d2-a5f1-8c6bcf7ca9e6',
        eventLocation:
          'https://static.huanbeipic.com/usertracking/ednkc29k9vk1.PNGjpg',
        eventName: '逾期影响_返回_元素点击',
        eventNameContent: '返回',
        eventType: 'elementClick',
        id: 655,
        properties: [],
        status: 0,
      },
    ],
    pageId: 174,
    pageKey: 'Repay_impact_of_Overdue',
    pageName: '逾期影响',
  },
];

// 还款6.1 埋点数据：格式化数据
const norTrackData = formatTrackData(originData)[1]; // 输出值即为埋点数据
*/

const pageIdMap = {
  /* 借还记录  分 借/还 两部分 */
  tradeRecordHome: { key: '146', name: '借还记录' },
  tradeRecordHomeLoan: { key: '135', name: '借还记录' },
  /* 借还详情页V2 + 补充 */
  tradeRecordLoanDetail: { key: '134', name: '借还详情页V2' },
  tradeRecordLoanDetailExtra: { key: '81', name: '借还详情页V2' },
  /* 还款详情  loanTradeRecordsV2 埋点平台写的是‘借还记录V2’ 更正为 ‘还款详情V2’ */
  tradeRecordRepayDetail: { key: '7', name: '还款详情V2' },
  /* 借款明细 */
  tradeRecordLoanInfo: { key: '173', name: '借款明细' },
};

/* 还款6.1埋点01 */
const trackData01 = {
  '7': {
    page7_1_573: {
      eventName: '借还记录V2_还款方式tag_元素曝光',
      eventKey: 'b80f25f4-fa25-46d5-a3a9-bec96783c383',
      eventType: '$show',
    },
    page7_2_574: {
      eventName: '借还记录V2_返现话术_元素曝光',
      eventKey: 'f7042b92-04e4-4aae-b90e-d02b9470ceba',
      eventType: '$show',
    },
    page7_3_575: {
      eventName: '借还记录V2_支付明细_元素曝光',
      eventKey: '1a87962d-d8b5-4fc4-b99c-44e97131e934',
      eventType: '$show',
    },
    page7_4_576: {
      eventName: '借还记录V2_支付明细_元素点击',
      eventKey: 'ea5eac97-369f-419f-a6a2-722ce80f734c',
      eventType: '$click',
    },
  },
  '8': {
    page8_1_577: {
      eventName: '还款详情V2_API渠道logo_元素曝光',
      eventKey: '5e0cb12d-61c1-469a-9afe-8f4eb7828e2d',
      eventType: '$show',
    },
    page8_2_578: {
      eventName: '还款详情V2_API渠道说明_元素曝光',
      eventKey: '220e3f90-aedd-42b8-9e06-f81853f8ceff',
      eventType: '$show',
    },
  },
  '87': {
    page87_1_579: {
      eventName: '我的账单_跑马灯话术_元素曝光',
      eventKey: '1fa32092-9c06-47c0-b5e0-225c90c41844',
      eventType: '$show',
    },
    page87_2_580: {
      eventName: '我的账单_借还记录入口_元素曝光',
      eventKey: '12ba89fb-2d50-4210-98ba-9a3c61d2bf2d',
      eventType: '$show',
    },
    page87_3_581: {
      eventName: '我的账单_绑卡栏位话术_{话术明细}_元素曝光',
      eventKey: 'bcd7fe35-0190-42d0-9af6-b2a71cf03cb3',
      eventType: '$show',
    },
    page87_4_582: {
      eventName: '我的账单_{账单筛选}_元素点击',
      eventKey: '0bb858aa-bf0b-447a-ab23-c5c3f3120480',
      eventType: '$click',
    },
    page87_5_583: {
      eventName: '我的账单_还款计划入口_元素曝光',
      eventKey: '97517781-8334-43cd-a83f-89f029e98f31',
      eventType: '$show',
    },
    page87_6_584: {
      eventName: '我的账单_逾期tag展示_元素曝光',
      eventKey: '883a5236-b60d-49ba-94b7-44be1641b444',
      eventType: '$show',
    },
    page87_7_585: {
      eventName: '我的账单_协商还款标志_元素曝光',
      eventKey: '376bd038-3b2a-4408-9600-58b43e760b3f',
      eventType: '$show',
    },
    page87_8_586: {
      eventName: '我的账单_还款指南展示_元素曝光',
      eventKey: 'd2d4bf42-0e98-4bb4-ad9f-2be1d137eb12',
      eventType: '$show',
    },
    page87_9_587: {
      eventName: '我的账单_还款指南_元素点击',
      eventKey: 'e22085ff-eae1-42dd-9f60-36e94ac786e9',
      eventType: '$click',
    },
    page87_10_588: {
      eventName: '我的账单_已还话术_元素曝光',
      eventKey: '4355c0af-c593-4ef9-a9f2-7db654ba2ef4',
      eventType: '$show',
    },
    page87_11_589: {
      eventName: '我的账单_返现话术_元素曝光',
      eventKey: 'b77a9c00-20d1-4ccb-bc8c-58ce2efe4482',
      eventType: '$show',
    },
    page87_12_590: {
      eventName: '我的账单_被置灰还款按钮_元素曝光',
      eventKey: '0be0a8e6-a08b-416d-ab27-4f4f3277bce7',
      eventType: '$show',
    },
    page87_13_591: {
      eventName: '我的账单_被置灰还款按钮_元素点击',
      eventKey: '734b9ecd-fd7e-4922-af5f-30b742d1797e',
      eventType: '$click',
    },
    page87_14_592: {
      eventName: '我的账单_未被置灰还款按钮_元素曝光',
      eventKey: '1e79b590-a15b-4630-84e6-29ef11119831',
      eventType: '$show',
    },
    page87_15_593: {
      eventName: '我的账单_未被置灰还款按钮_元素点击',
      eventKey: '446fdbd5-26f8-49cb-9e08-2300ae480e47',
      eventType: '$click',
    },
    page87_16_594: {
      eventName: '我的账单_借还记录入口_元素点击',
      eventKey: 'f05a6fbf-8141-467b-b454-e215e486464e',
      eventType: '$click',
    },
    page87_17_595: {
      eventName: '我的账单_跑马灯话术关闭_元素点击',
      eventKey: '6d0330c9-6aec-4fc1-b340-8c4fb6a74fe6',
      eventType: '$click',
    },
    page87_18_596: {
      eventName: '我的账单_绑卡栏位话术_{话术明细}_元素点击',
      eventKey: '1845da65-c9da-4f96-a18e-ff6380548bd3',
      eventType: '$click',
    },
    page87_19_597: {
      eventName: '我的账单_{账单筛选}_元素曝光',
      eventKey: 'ea25ba3d-e927-45b1-8430-7ba7cbcef5d0',
      eventType: '$show',
    },
    page87_20_598: {
      eventName: '我的账单_还款计划入口_元素点击',
      eventKey: 'e31d525e-68bc-4cc7-b6db-ce6cdaaa04ab',
      eventType: '$click',
    },
    page87_21_601: {
      eventName: '我的账单_全部账单_元素曝光',
      eventKey: '95ca4bdb-1eed-4a78-a862-a6ab79e87ec3',
      eventType: '$show',
    },
    page87_22_602: {
      eventName: '我的账单_全部账单_借还记录入口_元素曝光',
      eventKey: 'ad8faba8-d17a-4d1e-b6e8-735b1de7c079',
      eventType: '$show',
    },
    page87_23_603: {
      eventName: '我的账单_全部账单_借还记录入口_元素点击',
      eventKey: '229fe569-5bbe-4ec7-8780-81baa45d1c36',
      eventType: '$click',
    },
    page87_24_604: {
      eventName: '我的账单_全部账单_客服入口_元素曝光',
      eventKey: '4f2c0393-a26c-4eb5-95a0-af407201362a',
      eventType: '$show',
    },
    page87_25_605: {
      eventName: '我的账单_全部账单_逾期标志_元素曝光',
      eventKey: 'cdff215b-71d7-484d-b560-3b503edca5e4',
      eventType: '$show',
    },
    page87_26_606: {
      eventName: '我的账单_全部账单_月账单明细_元素点击',
      eventKey: '25e68b05-5631-4af6-9453-91d6988a80c7',
      eventType: '$click',
    },
    page87_27_607: {
      eventName: '我的账单_客服入口_元素曝光',
      eventKey: 'f80e9a19-984a-4899-b185-5475ac504d82',
      eventType: '$show',
    },
    page87_28_608: {
      eventName: '我的账单_客服入口_元素点击',
      eventKey: '01a31d69-8bb2-49b3-be53-dbebef99d257',
      eventType: '$click',
    },
    page87_29_609: {
      eventName: '我的账单_全部账单_客服入口_元素曝光',
      eventKey: '06f3154e-70d6-43f7-b696-804b64aeb60b',
      eventType: '$show',
    },
    page87_30_610: {
      eventName: '我的账单_不支持还款原因弹窗_元素曝光',
      eventKey: 'e7d7d7bc-90e6-4392-8eee-8f47b5f031d5',
      eventType: '$show',
    },
    page87_31_611: {
      eventName: '我的账单_全部账单_月账单明细_元素曝光',
      eventKey: 'c051dfb8-4cca-4c1a-a050-a98825903acb',
      eventType: '$show',
    },
    page87_32_612: {
      eventName: '我的账单_全部账单_月账单明细_逾期标志_元素曝光',
      eventKey: 'ad849bb3-21de-4697-b517-50cbeaa9175d',
      eventType: '$show',
    },
    page87_33_613: {
      eventName: '我的账单_全部账单_月账单明细_灵活还款_元素曝光',
      eventKey: '5e10b338-976f-4aa1-ae0f-42e61e930059',
      eventType: '$show',
    },
    page87_34_614: {
      eventName: '我的账单_全部账单_月账单明细_借款详情_元素点击',
      eventKey: '9d63ac91-e805-498d-b400-bbec7dc564a3',
      eventType: '$click',
    },
    page87_35_615: {
      eventName: '我的账单_全部账单_月账单明细_还享花账单详情_元素点击',
      eventKey: '70208544-cb2b-4ecc-a18f-e07a7d3fb5b7',
      eventType: '$click',
    },
  },
  '134': {
    page134_1_616: {
      eventName: '借还详情页V2_日历权限获取弹窗_元素曝光',
      eventKey: '80b7ec0f-8d4b-4d9c-b41c-50170fcb1a2d',
      eventType: '$show',
    },
    page134_2_617: {
      eventName: '借还详情页V2_日历权限获取_取消按钮_元素点击',
      eventKey: 'a444f961-1729-4daa-a8be-fe2f32154a67',
      eventType: '$click',
    },
    page134_3_618: {
      eventName: '借还详情页V2_日历权限获取_去设置按钮_元素点击',
      eventKey: '905f49dd-7683-49d9-a5a8-6107a3fd6b37',
      eventType: '$click',
    },
    page134_4_656: {
      eventName: '借还详情页V2_借款明细入口_元素曝光',
      eventKey: '31630c58-44ee-4953-97e3-1aaab2990018',
      eventType: '$show',
    },
    page134_5_657: {
      eventName: '借还详情页V2_借款明细入口_元素点击',
      eventKey: '9f545160-deb0-469e-bf1d-91e5f95c1884',
      eventType: '$click',
    },
    page134_6_658: {
      eventName: '借还详情页V2_还款记录tab_元素点击',
      eventKey: '6096b398-7eef-46f3-9ae4-c9e656797ede',
      eventType: '$click',
    },
    page134_7_659: {
      eventName: '借还详情页V2_还款计划tab_元素点击',
      eventKey: '58d482cc-a4fc-4696-bb25-e719ffbc8fbc',
      eventType: '$click',
    },
    page134_8_660: {
      eventName: '借还详情页V2_返现tag_元素曝光',
      eventKey: '94c7afd9-2f4c-49bb-aa86-83535f73fc93',
      eventType: '$show',
    },
    page134_9_661: {
      eventName: '借还详情页V2_返现话术_{话术内容}_元素曝光',
      eventKey: 'd5066146-36a6-4926-9372-61f09d18e155',
      eventType: '$show',
    },
    page134_10_662: {
      eventName: '借还详情页V2_还款记录详情展示按钮_元素曝光',
      eventKey: '262b1b8e-b310-45ce-b968-f7c4f21f0685',
      eventType: '$show',
    },
    page134_11_663: {
      eventName: '借还详情页V2_还款记录详情展示按钮_元素点击',
      eventKey: 'dfc2478a-7ec7-4524-9bfc-ded24f240e6e',
      eventType: '$click',
    },
    page134_12_664: {
      eventName: '借还详情页V2_逾期合并还款页面_元素曝光',
      eventKey: '67764171-f184-478c-84ef-e93b6f8c2069',
      eventType: '$show',
    },
    page134_13_665: {
      eventName: '借还详情页V2_逾期合并还款页面_逾期标识_元素曝光',
      eventKey: '22b8d438-736f-457d-9cd2-0eb211f5dd27',
      eventType: '$show',
    },
    page134_14_666: {
      eventName: '借还详情页V2_逾期合并还款_分期勾选框_元素曝光',
      eventKey: 'a17e3617-ad3e-4f94-beac-a444d99105c8',
      eventType: '$show',
    },
    page134_15_667: {
      eventName: '借还详情页V2_逾期合并还款_分期勾选框_元素点击',
      eventKey: 'c3aea915-da9a-4bbd-9fa9-bc440baebd51',
      eventType: '$click',
    },
    page134_16_668: {
      eventName: '借还详情页V2_逾期合并还款_全选_元素点击',
      eventKey: '08aa6b12-dd43-4d8f-ad66-0f0fa5d52c02',
      eventType: '$click',
    },
    page134_17_669: {
      eventName: '借还详情页V2_已还话术_元素曝光',
      eventKey: 'e342cc0c-2b65-428a-8b84-9fb7cd252d23',
      eventType: '$show',
    },
    page134_18_670: {
      eventName: '借还详情页V2_已还话术_元素点击',
      eventKey: '9a6fe997-e5b8-4216-819c-495421653ad8',
      eventType: '$click',
    },
    page134_19_671: {
      eventName: '借还详情页V2_还款返现话术_元素曝光',
      eventKey: '5fbccda8-f2ad-4a03-b500-b13296c65952',
      eventType: '$show',
    },
    page134_20_672: {
      eventName: '借还详情页V2_立即还款_元素点击',
      eventKey: '6a29f84c-82f4-48d5-a7dc-f5ed10958247',
      eventType: '$click',
    },
    page134_21_673: {
      eventName: '借还详情页V2_还款规则_元素曝光',
      eventKey: 'd7e15655-5b0e-4ff7-9e09-36e60e10a6f2',
      eventType: '$show',
    },
    page134_22_674: {
      eventName: '借还详情页V2_还款规则_元素点击',
      eventKey: '586c27db-009c-429b-a3f6-4b2c181d6329',
      eventType: '$click',
    },
    page134_23_675: {
      eventName: '借还详情页V2_借还状态{状态明细}_元素曝光',
      eventKey: '0267103b-34e0-4992-9515-da815fd5b5a9',
      eventType: '$show',
    },
    page134_24_676: {
      eventName: '借还详情页V2_优惠券栏位_元素曝光',
      eventKey: '63f79cc2-784a-41d5-b1a0-6cc86c57e9af',
      eventType: '$show',
    },
    page134_25_677: {
      eventName: '借还详情页V2_优惠券详情入口_元素点击',
      eventKey: '7b6ee683-9588-4ee2-bae4-d4c529bcb57c',
      eventType: '$click',
    },
    page134_26_678: {
      eventName: '借还详情页V2_还款提醒_逾期还款提醒_元素曝光',
      eventKey: 'e80270fd-7520-4afe-b6fc-d27b64577a54',
      eventType: '$show',
    },
    page134_27_679: {
      eventName: '借还详情页V2_还款提醒_未逾期还款提醒_元素曝光',
      eventKey: 'e63b5577-0f94-466f-a069-7dbe09129597',
      eventType: '$show',
    },
    page134_28_680: {
      eventName: '借还详情页V2_查看逾期影响_元素点击',
      eventKey: '91563062-72f0-4c4b-84c2-9d75624d60ab',
      eventType: '$click',
    },
    page134_29_681: {
      eventName: '借还详情页V2_逾期还款栏位_元素曝光',
      eventKey: '2dc530e2-dd00-4b94-a493-72b1f27196c6',
      eventType: '$show',
    },
    page134_30_682: {
      eventName: '借还详情页V2_立即还款栏位_元素曝光',
      eventKey: '7d80c632-22b4-43ba-8550-5eeaf56633e8',
      eventType: '$show',
    },
    page134_31_683: {
      eventName: '借还详情页V2_立即还款_元素点击',
      eventKey: '403d9bc1-7eb3-46f6-a31a-bcc77de8550f',
      eventType: '$click',
    },
    page134_32_684: {
      eventName: '借还详情页V2_去还逾期_元素点击',
      eventKey: '04aae764-bac6-4fec-accd-b4ae1ca6f68f',
      eventType: '$click',
    },
    page134_33_685: {
      eventName: '借还详情页V2_逾期tag展示_元素曝光',
      eventKey: '23629cb1-ca01-40ce-8305-2c4da25473ff',
      eventType: '$show',
    },
    page134_34_686: {
      eventName: '借还详情页V2_提前还款按钮吸底_元素曝光',
      eventKey: 'b88bc96e-9be1-4f62-8e18-c5fbbd793507',
      eventType: '$show',
    },
    page134_35_687: {
      eventName: '借还详情页V2_提前还款按钮吸底_元素点击',
      eventKey: '4c0d62e0-4f39-446e-b0a9-1401d481f17f',
      eventType: '$click',
    },
    page134_36_688: {
      eventName: '借还详情页V2_还款规则_我知道了_元素点击',
      eventKey: 'f9505cbf-e8e3-4fb6-93a9-4d8ade780881',
      eventType: '$click',
    },
    page134_37_689: {
      eventName: '借还详情页V2_还款规则_关闭_元素点击',
      eventKey: 'e90f4692-accf-4a8b-8ff5-044f172c640d',
      eventType: '$click',
    },
    page134_38_690: {
      eventName: '借还详情页V2_还款处理中_元素曝光',
      eventKey: 'e1da4f84-e2f7-4be2-acf9-1558ff257c37',
      eventType: '$show',
    },
    page134_39_691: {
      eventName: '借还详情页V2_还款处理中按钮_元素点击',
      eventKey: 'fee97078-2474-4061-b254-aada1f9d207c',
      eventType: '$click',
    },
    page134_40_692: {
      eventName: '借还详情页V2_还款日历提醒权限获取弹窗_元素曝光',
      eventKey: '51353ba3-adff-4677-aeea-eb4f44075338',
      eventType: '$show',
    },
    page134_41_693: {
      eventName: '借还详情页V2_提前还款按钮跟随_元素曝光',
      eventKey: 'd7b0de2d-4636-431f-94d8-aefad1104560',
      eventType: '$show',
    },
    page134_42_694: {
      eventName: '借还详情页V2_提前还款按钮跟随_元素点击',
      eventKey: 'cd774439-9a89-4d85-8f95-d690b38844c4',
      eventType: '$click',
    },
    page134_43_695: {
      eventName: '借还详情页V2_还款计划折叠_元素曝光',
      eventKey: 'd1a7c22f-e7a6-4773-be4c-1303e64a7e0b',
      eventType: '$show',
    },
    page134_44_696: {
      eventName: '借还详情页V2_还款计划展开_元素点击',
      eventKey: 'ed52b15d-fa97-4018-aad3-1b92500e4fc7',
      eventType: '$click',
    },
  },
  '135': {
    page135_1_697: {
      eventName: '借还记录_还款记录tab_元素点击',
      eventKey: '3557b470-ebbf-418c-a78e-578ebd27738d',
      eventType: '$click',
    },
    page135_2_698: {
      eventName: '借还记录_借款详情入口_元素点击',
      eventKey: 'fb611798-bc28-472d-bcdf-efa06927d55e',
      eventType: '$click',
    },
    page135_3_699: {
      eventName: '借还记录_客服入口_元素曝光',
      eventKey: '148d1d35-ecda-4b6d-9282-08a5d87fd53d',
      eventType: '$show',
    },
    page135_4_700: {
      eventName: '借还记录_客服入口_元素点击',
      eventKey: '9f577c98-d984-4125-b481-1eac2ddcf49a',
      eventType: '$click',
    },
    page135_5_701: {
      eventName: '借还记录_还享花交易明细展开_元素点击',
      eventKey: 'a8a26b22-766f-4366-b20a-e79be339e34f',
      eventType: '$click',
    },
    page135_6_702: {
      eventName: '借还记录_还享花享优惠tag_元素曝光',
      eventKey: '1002b2b3-79fa-458a-8c5b-acb5761063b7',
      eventType: '$show',
    },
    page135_7_703: {
      eventName: '借还记录_还享花交易明细入口_元素点击',
      eventKey: 'd049f038-a1bc-4b9d-9ab5-8f098752b8d5',
      eventType: '$click',
    },
  },
  '146': {
    page146_1_619: {
      eventName: '借还记录_还款记录页_借还icon_元素曝光',
      eventKey: '0ed17405-a859-4267-90a0-dc420a1162ed',
      eventType: '$show',
    },
    page146_2_620: {
      eventName: '借还记录_还款记录页_还享花icon_元素曝光',
      eventKey: 'b7419227-3ad0-4750-a87f-7823e9c2fe86',
      eventType: '$show',
    },
    page146_3_621: {
      eventName: '借还记录_还款记录页_还款结果原因提示图标_元素曝光',
      eventKey: 'e7ca36b3-dbb3-418a-9d28-a2d1264439cc',
      eventType: '$show',
    },
    page146_4_622: {
      eventName: '借还记录_还款记录页_还款结果原因提示图标_元素点击',
      eventKey: 'f81d9b3b-29d2-4cfb-a4d0-27ab867d05a9',
      eventType: '$click',
    },
    page146_5_623: {
      eventName: '借还记录_还款记录页_还款详情入口_元素点击',
      eventKey: 'ea63c477-8d72-4c78-857f-9f4ec780ab38',
      eventType: '$click',
    },
    page146_6_624: {
      eventName: '借还记录_还款记录页_还款记录_客服入口_元素曝光',
      eventKey: '06b7c716-69e7-4897-801a-a507c81f5c31',
      eventType: '$show',
    },
    page146_7_625: {
      eventName: '借还记录_还款记录页_还款记录_客服入口_元素点击',
      eventKey: 'd947c674-7cfd-4fd3-8729-065e3358c478',
      eventType: '$click',
    },
    page146_8_626: {
      eventName: '借还记录_还款记录页_还款记录_借还记录入口_元素点击',
      eventKey: '2893e30d-4f78-4076-9383-2e2f4f26fd05',
      eventType: '$click',
    },
    page146_9_627: {
      eventName: '借还记录_还款记录页_还款结果原因弹窗_元素曝光',
      eventKey: '7943677e-af2e-4381-a082-b32ee091f792',
      eventType: '$show',
    },
  },
  '170': {
    page170_1_628: {
      eventName: '全部账单_全部账单_客服入口_元素曝光',
      eventKey: 'c6f2bf0f-5ae2-4048-8583-0261cb7e6300',
      eventType: '$show',
    },
    page170_2_629: {
      eventName: '全部账单_全部账单_客服入口_元素点击',
      eventKey: '75d816a3-077f-4b0c-a37e-478a94cf8b61',
      eventType: '$click',
    },
    page170_3_630: {
      eventName: '全部账单_全部账单_借还记录入口_元素曝光',
      eventKey: '0993f774-2462-46bc-a25f-cc2a8d8e3837',
      eventType: '$show',
    },
    page170_4_631: {
      eventName: '全部账单_全部账单_借还记录入口_元素点击',
      eventKey: 'c0ff43b4-3817-4fdc-85bf-9c5db0e0f60e',
      eventType: '$click',
    },
    page170_5_632: {
      eventName: '全部账单_全部账单_逾期标志_元素曝光',
      eventKey: 'ebb6994d-0371-4df7-b06c-795046ff8d5a',
      eventType: '$show',
    },
    page170_6_633: {
      eventName: '全部账单_全部账单_月账单明细入口_元素点击',
      eventKey: '24220841-bc28-4c27-9fb9-02d3967a8158',
      eventType: '$click',
    },
  },
  '171': {
    page171_1_634: {
      eventName: '月账单明细_全部账单_月账单明细_灵活还款_元素曝光',
      eventKey: '1a64642e-6540-4f9f-999c-44b45db6704c',
      eventType: '$show',
    },
    page171_2_635: {
      eventName: '月账单明细_全部账单_月账单明细_逾期标志_元素曝光',
      eventKey: 'b5350ad3-0600-45c6-97f2-508c16d574ff',
      eventType: '$show',
    },
    page171_3_636: {
      eventName: '月账单明细_全部账单_月账单明细_借款详情_元素点击',
      eventKey: 'a6ba7575-04f3-4d55-aca2-2f681f08ac26',
      eventType: '$click',
    },
    page171_4_637: {
      eventName: '月账单明细_全部账单_月账单明细_还享花账单详情_元素点击',
      eventKey: 'caaced4b-cfb0-496c-9624-2e56432ab8e5',
      eventType: '$click',
    },
  },
  '172': {
    page172_1_638: {
      eventName: '已使用优惠券_优惠券提示话术_元素曝光',
      eventKey: '2b3283c8-f0a1-4fd8-b428-6bc0321d15bc',
      eventType: '$show',
    },
    page172_2_639: {
      eventName: '已使用优惠券_客服入口_元素曝光',
      eventKey: '64152986-095e-4f28-8cb6-33c497813910',
      eventType: '$show',
    },
    page172_3_640: {
      eventName: '已使用优惠券_客服入口_元素点击',
      eventKey: '4c18b4b1-49f9-45c1-8d50-ce7ea36fc465',
      eventType: '$click',
    },
    page172_4_641: {
      eventName: '已使用优惠券_优惠券详细信息_元素点击',
      eventKey: '8b744fc3-7393-4a07-9bd3-877260e30e04',
      eventType: '$click',
    },
  },
  '173': {
    page173_1_642: {
      eventName: '借款明细_客服入口_元素曝光',
      eventKey: '51d8e1b0-18f5-46e8-a0bc-264503207403',
      eventType: '$show',
    },
    page173_2_643: {
      eventName: '借款明细_客服入口_元素点击',
      eventKey: 'e02aac28-5fa6-46fe-96d5-12db77d39e68',
      eventType: '$click',
    },
    page173_3_644: {
      eventName: '借款明细_订单号复制_元素点击',
      eventKey: '6d6bea70-5113-4788-951f-7574171f50c0',
      eventType: '$click',
    },
    page173_4_645: {
      eventName: '借款明细_借款用途凭证待上传_元素曝光',
      eventKey: '67eeb1ef-e746-423f-b32d-51aea6f8c83b',
      eventType: '$show',
    },
    page173_5_646: {
      eventName: '借款明细_借款用途凭证上传_元素点击',
      eventKey: '0bed34dc-ab11-402e-8399-131eaf460821',
      eventType: '$click',
    },
    page173_6_647: {
      eventName: '借款明细_借款用途凭证已上传_元素曝光',
      eventKey: '25bea070-287d-4bcc-b341-eefd8b80c7ce',
      eventType: '$show',
    },
    page173_7_648: {
      eventName: '借款明细_添加还款提醒日历按钮_元素曝光',
      eventKey: 'a05398d4-a154-42a3-9554-4f3bccd0fd95',
      eventType: '$show',
    },
    page173_8_649: {
      eventName: '借款明细_添加还款提醒日历按钮_元素点击',
      eventKey: '82c896b1-4c70-4049-babd-1eefb9a563dc',
      eventType: '$click',
    },
    page173_9_650: {
      eventName: '借款明细_联合贷说明话术_元素曝光',
      eventKey: 'b83f095b-970a-434a-a6da-3493a1996cd3',
      eventType: '$show',
    },
    page173_10_651: {
      eventName: '借款明细_联合贷说明icon_元素点击',
      eventKey: '511b9db1-c406-4822-86f8-4d2e73c02048',
      eventType: '$click',
    },
    page173_11_652: {
      eventName: '借款明细_联合贷详情说明_元素曝光',
      eventKey: 'aeee52cd-e30a-4228-a6d2-b58c7a106978',
      eventType: '$show',
    },
    page173_12_704: {
      eventName: '借款明细_联合贷详细说明页面_我知道了_元素点击',
      eventKey: '65c029c6-cdc4-4b56-b5d3-47e517e88f30',
      eventType: '$click',
    },
    page173_13_705: {
      eventName: '借款明细_联合贷详细说明页面_关闭叉_元素点击',
      eventKey: 'a0632727-121d-4ea0-8b72-40201fc07e60',
      eventType: '$click',
    },
  },
  '174': {
    page174_1_653: {
      eventName: '逾期影响_客服入口_元素曝光',
      eventKey: 'e2c171db-78f9-43c8-add6-3812e41c1473',
      eventType: '$show',
    },
    page174_2_654: {
      eventName: '逾期影响_客服入口_元素点击',
      eventKey: 'c750e49f-91a6-4a3f-a324-bd61f48336fa',
      eventType: '$click',
    },
    page174_3_655: {
      eventName: '逾期影响_返回_元素点击',
      eventKey: 'dd58cbbd-d34b-49d2-a5f1-8c6bcf7ca9e6',
      eventType: '$click',
    },
  },
};

/* 还款6.1补充埋点 ———— 借还详情页V2 (需要埋入 订单号分期号数据) */
const trackData02 = {
  '81': {
    page81_1_811: {
      eventName: '借还详情页V2_还款计划tab_元素曝光',
      eventKey: '0290ed1b-f050-47dc-8074-6a2a4e0760f4',
      eventType: '$show',
    },
    page81_2_812: {
      eventName: '借还详情页V2_去还逾期_元素曝光',
      eventKey: 'a2f7b12a-6860-4420-ae56-1943fe896079',
      eventType: '$show',
    },
    page81_3_813: {
      eventName: '借还详情页V2_立即还款按钮_元素点击',
      eventKey: '73fec3eb-2626-4edd-b09a-f87d5ce38d5e',
      eventType: '$click',
    },
    page81_4_814: {
      eventName: '借还详情页V2_提前还款按钮_元素点击',
      eventKey: '6fa9804b-b465-46fa-b154-3540ed77bd3d',
      eventType: '$click',
    },
    page81_5_815: {
      eventName: '借还详情页V2_逾期合并还款页面_元素曝光',
      eventKey: '4744686a-d802-446f-aca6-e2074a591d2f',
      eventType: '$show',
    },
    page81_6_816: {
      eventName: '借还详情页V2_立即还款_元素点击',
      eventKey: 'd8ec806f-560f-48d5-a937-c4656c59660e',
      eventType: '$click',
    },
    page81_7_817: {
      eventName: '借还详情页V2_提前还款按钮吸底_元素曝光',
      eventKey: 'd8ca57e1-a878-4a91-a71e-4a1ae4530163',
      eventType: '$show',
    },
    page81_8_818: {
      eventName: '借还详情页V2_去还逾期_元素点击',
      eventKey: '8918b3a0-9659-4aed-8f2a-14af49775c76',
      eventType: '$click',
    },
    // 2025/10/13 补充埋点-轻资产资方电话相关
    page81_9_871: {
      eventName: '借还详情页V2_轻资产资方联系方式_元素曝光',
      eventKey: 'def40c78-2611-4d6d-a33b-dc02f7cfa9b9',
      eventType: '$show',
    },
    page81_9_872: {
      eventName: '借还详情页V2_轻资产资方联系方式_元素点击',
      eventKey: '1f591b43-a6dc-41c6-8b37-9c7e426e76bb',
      eventType: '$click',
    },
    page81_9_873: {
      eventName: '借还详情页V2_轻资产资方联系电话弹窗_元素曝光',
      eventKey: '0464fc4a-8b81-48ff-9b25-b3ebd29ccc55',
      eventType: '$show',
    },
    page81_9_874: {
      eventName: '借还详情页V2_轻资产资方联系方式弹窗_呼叫_元素点击',
      eventKey: '0a5be86c-78ad-49b9-97d9-a0b45419ca54',
      eventType: '$click',
    },
    page81_9_875: {
      eventName: '借还详情页V2_轻资产资方联系方式弹窗_取消_元素点击',
      eventKey: '445b0c00-c136-4ae9-98e3-26f3bf391db8',
      eventType: '$click',
    },
  },
};

const trackData = {
  ...trackData01,
  ...trackData02,
};

const getTrackData = (idName: string) => {
  return trackData?.[`${pageIdMap[idName]?.key}`];
};
const getTrackPageName = (idName: string) => {
  return pageIdMap[idName]?.name;
};

const formatEventData = (obj, ...args) => {
  if (!obj || !obj?.eventName || typeof obj?.eventName !== 'string') {
    return null;
  }
  if (args.length >= 1) {
    const { eventName = '' } = obj || {};
    let replacedMessage = eventName;

    for (let i = 0; i < args.length; i++) {
      const pattern = /{.*?}/g;
      const matched = pattern.exec(replacedMessage);

      if (matched !== null) {
        const placeholder = matched[0];
        const replacement = args[i];
        replacedMessage = replacedMessage.replace(placeholder, replacement);
        // console.log('debug-exmsg', replacedMessage);
      }
    }

    return {
      ...obj,
      eventName: replacedMessage,
    };
  } else {
    // throw new Error("At least one additional string argument is required");
    return obj;
  }
};

export { formatEventData, getTrackData, getTrackPageName, trackData };
