INSERT IGNORE INTO sys_role (id, name, code, data_scope, perms, status, remark, create_time, update_time) VALUES
(1, '超级管理员', 'admin', 1, NULL, 1, '系统内置角色，拥有全部权限', NOW(), NOW()),
(2, '销售经理', 'manager', 1,
 'crm:dashboard:view crm:customer:list crm:customer:add crm:customer:edit crm:customer:delete crm:customer:import crm:customer:export crm:contact:list crm:contact:add crm:contact:edit crm:contact:delete crm:lead:list crm:lead:add crm:lead:edit crm:lead:delete crm:lead:convert crm:opportunity:list crm:opportunity:add crm:opportunity:edit crm:opportunity:delete crm:followup:list crm:followup:add crm:followup:edit crm:followup:delete crm:contract:list crm:contract:add crm:contract:edit crm:contract:delete crm:payment:list crm:payment:add crm:payment:edit crm:payment:delete',
 1, '可查看与管理全部客户及销售数据', NOW(), NOW()),
(3, '销售顾问', 'sales', 4,
 'crm:dashboard:view crm:customer:list crm:customer:add crm:customer:edit crm:contact:list crm:contact:add crm:contact:edit crm:lead:list crm:lead:add crm:lead:edit crm:lead:convert crm:opportunity:list crm:opportunity:add crm:opportunity:edit crm:followup:list crm:followup:add crm:followup:edit crm:contract:list crm:contract:add crm:contract:edit crm:payment:list crm:payment:add crm:payment:edit',
 1, '仅可管理本人负责的客户与销售数据', NOW(), NOW());

INSERT IGNORE INTO crm_customer (id, name, industry, level, source, phone, website, region, address, owner_id, tags, status, last_follow_time, remark, create_time, update_time, deleted) VALUES
(1, '华腾科技有限公司', '互联网/软件', 'A', '官网表单', '021-68880101', 'https://www.huatec.cn', '华东', '上海市浦东新区张江高科技园区博云路 88 号', 2, '重点客户,数字化', 1, DATE_SUB(NOW(), INTERVAL 6 HOUR), '年度数字化办公平台合作客户，续约意愿高', DATE_SUB(NOW(), INTERVAL 210 DAY), DATE_SUB(NOW(), INTERVAL 6 HOUR), 0),
(2, '云启信息技术股份有限公司', '互联网/软件', 'A', '老客户转介绍', '0571-88901234', 'https://www.yunqi.com', '华东', '杭州市余杭区文一西路 969 号', 3, '战略客户,数据中台', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), '数据中台标杆客户，关注安全合规能力', DATE_SUB(NOW(), INTERVAL 190 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(3, '恒远精密制造有限公司', '制造业', 'B', '市场活动', '0512-66881234', NULL, '华东', '苏州市工业园区星湖街 328 号', 3, '制造业,MES', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), '智能制造转型项目，预算充足', DATE_SUB(NOW(), INTERVAL 165 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(4, '星联传媒集团有限公司', '传媒', 'B', '渠道合作', '010-85321000', 'https://www.xinglian.cn', '华北', '北京市朝阳区建国路 89 号', 4, '内容营销', 1, DATE_SUB(NOW(), INTERVAL 5 DAY), '内容管理平台选型中，决策周期较长', DATE_SUB(NOW(), INTERVAL 140 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(5, '蓝湾生物医药股份有限公司', '医疗健康', 'A', '市场活动', '021-55667788', 'https://www.lanwanbio.com', '华东', '上海市闵行区紫竹科学园区 15 号楼', 2, '重点客户,实验室', 1, DATE_SUB(NOW(), INTERVAL 3 DAY), 'LIMS 一期已交付，二期需求正在规划', DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(6, '智汇未来教育科技有限公司', '教育', 'C', '官网表单', '0755-86543210', NULL, '华南', '深圳市南山区科技南十二路 18 号', 4, '在线教育', 2, DATE_SUB(NOW(), INTERVAL 40 DAY), '客户预算冻结，暂缓跟进', DATE_SUB(NOW(), INTERVAL 100 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY), 0),
(7, '金桥智慧物流有限公司', '物流供应链', 'B', '电话营销', '020-38886666', 'https://www.jinqiao56.com', '华南', '广州市天河区珠江新城华夏路 26 号', 3, '物流,可视化', 1, DATE_SUB(NOW(), INTERVAL 8 HOUR), '调度可视化系统运行稳定，有增购意愿', DATE_SUB(NOW(), INTERVAL 85 DAY), DATE_SUB(NOW(), INTERVAL 8 HOUR), 0),
(8, '极目智能科技有限公司', '互联网/软件', 'A', '社交媒体', '0755-22334455', 'https://www.jimu.ai', '华南', '深圳市南山区粤海街道科技园', 4, 'AI,高增长', 1, DATE_SUB(NOW(), INTERVAL 4 DAY), 'AI 客户运营场景，增长势头强劲', DATE_SUB(NOW(), INTERVAL 70 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(9, '山海新能源集团有限公司', '能源', 'B', '渠道合作', '029-87654321', NULL, '西北', '西安市高新区锦业路 69 号', 2, '新能源,集团客户', 1, DATE_SUB(NOW(), INTERVAL 6 DAY), '集团级智慧巡检项目，正在评估供应商', DATE_SUB(NOW(), INTERVAL 55 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), 0),
(10, '澄明医疗器械有限公司', '医疗健康', 'B', '老客户转介绍', '0512-69998888', 'https://www.chengmingmed.com', '华东', '苏州市高新区科技城锦峰路 8 号', 3, '医疗器械', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), '经销商管理系统需求明确', DATE_SUB(NOW(), INTERVAL 42 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(11, '漫游文旅集团有限公司', '文旅', 'C', '市场活动', '028-86661234', NULL, '西南', '成都市武侯区天府大道北段 1700 号', 4, '文旅,票务', 1, DATE_SUB(NOW(), INTERVAL 9 DAY), '景区票务系统方案宣讲阶段', DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), 0),
(12, '拾光新零售有限公司', '零售', 'B', '官网表单', '021-64320011', 'https://www.shiguang.com', '华东', '上海市静安区南京西路 1266 号', 3, '新零售,会员运营', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), '会员营销平台试用中', DATE_SUB(NOW(), INTERVAL 21 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(13, '天工建筑设计研究院', '建筑', 'C', '电话营销', '025-84556677', NULL, '华东', '南京市秦淮区中山东路 300 号', 4, '设计院', 2, DATE_SUB(NOW(), INTERVAL 30 DAY), '项目周期长，保持轻度触达', DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY), 0),
(14, '新程汽车零部件股份有限公司', '汽车', 'A', '渠道合作', '0574-87112222', 'https://www.xincheng-auto.cn', '华东', '宁波市鄞州区天童南路 777 号', 2, '重点客户,供应链', 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), '供应链协同项目已启动实施', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 12 HOUR), 0);

INSERT IGNORE INTO crm_contact (id, customer_id, name, title, phone, email, wechat, is_primary, owner_id, remark, create_time, update_time, deleted) VALUES
(1, 1, '张伟', '技术总监', '13800001111', 'zhangwei@huatec.cn', 'zhangwei_h', 1, 2, '技术决策人', DATE_SUB(NOW(), INTERVAL 200 DAY), DATE_SUB(NOW(), INTERVAL 200 DAY), 0),
(2, 1, '李娜', '采购经理', '13800002222', 'lina@huatec.cn', 'lina_hn', 0, 2, '商务对接人', DATE_SUB(NOW(), INTERVAL 180 DAY), DATE_SUB(NOW(), INTERVAL 180 DAY), 0),
(3, 2, '王强', 'CIO', '13800003333', 'wangqiang@yunqi.com', 'wq_cto', 1, 3, '技术委员会主席', DATE_SUB(NOW(), INTERVAL 185 DAY), DATE_SUB(NOW(), INTERVAL 185 DAY), 0),
(4, 2, '沈梦', '战略投资部经理', '13800003344', 'shenmeng@yunqi.com', NULL, 0, 3, '负责生态合作', DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_SUB(NOW(), INTERVAL 90 DAY), 0),
(5, 3, '刘洋', '项目经理', '13800004444', 'liuyang@hengyuan.cn', 'liuyang_pm', 1, 3, '制造 IT 项目负责人', DATE_SUB(NOW(), INTERVAL 160 DAY), DATE_SUB(NOW(), INTERVAL 160 DAY), 0),
(6, 4, '陈晨', '市场总监', '13800005555', 'chenchen@xinglian.cn', 'chenchen_mkt', 1, 4, '品牌与内容负责人', DATE_SUB(NOW(), INTERVAL 135 DAY), DATE_SUB(NOW(), INTERVAL 135 DAY), 0),
(7, 5, '赵敏', '研发副总', '13800006666', 'zhaomin@lanwanbio.com', 'zhaomin_lab', 1, 2, '实验室信息化负责人', DATE_SUB(NOW(), INTERVAL 115 DAY), DATE_SUB(NOW(), INTERVAL 115 DAY), 0),
(8, 6, '许飞', '校长助理', '13800007777', 'xufei@zhihui.edu', NULL, 1, 4, '预算审批人', DATE_SUB(NOW(), INTERVAL 95 DAY), DATE_SUB(NOW(), INTERVAL 95 DAY), 0),
(9, 7, '孙浩', '信息中心主任', '13800008888', 'sunhao@jinqiao56.com', 'sunhao_it', 1, 3, '物流系统负责人', DATE_SUB(NOW(), INTERVAL 80 DAY), DATE_SUB(NOW(), INTERVAL 80 DAY), 0),
(10, 8, '周杰', '创始人 & CEO', '13800009999', 'zhoujie@jimu.ai', 'zhoujie_ai', 1, 4, '最终决策人', DATE_SUB(NOW(), INTERVAL 65 DAY), DATE_SUB(NOW(), INTERVAL 65 DAY), 0),
(11, 9, '吴迪', '数字化部部长', '13800010001', 'wudi@shanhaiene.com', NULL, 1, 2, '集团数字化负责人', DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_SUB(NOW(), INTERVAL 50 DAY), 0),
(12, 10, '郑爽', '供应链总监', '13800010002', 'zhengshuang@chengmingmed.com', 'zs_supply', 1, 3, '经销商业务负责人', DATE_SUB(NOW(), INTERVAL 38 DAY), DATE_SUB(NOW(), INTERVAL 38 DAY), 0),
(13, 11, '冯远', '运营总监', '13800010003', 'fengyuan@manyou.com', NULL, 1, 4, '景区运营负责人', DATE_SUB(NOW(), INTERVAL 26 DAY), DATE_SUB(NOW(), INTERVAL 26 DAY), 0),
(14, 12, '蒋欣', '会员运营负责人', '13800010004', 'jiangxin@shiguang.com', 'jiangxin_vip', 1, 3, '会员体系负责人', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 18 DAY), 0),
(15, 13, '韩磊', '设计总监', '13800010005', 'hanlei@tiangong.cn', NULL, 1, 4, '数字化需求提出人', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY), 0),
(16, 14, '曹阳', 'IT 负责人', '13800010006', 'caoyang@xincheng-auto.cn', 'caoyang_it', 1, 2, '供应链系统对接人', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0);

INSERT IGNORE INTO crm_lead (id, name, company, phone, email, source, status, owner_id, converted_customer_id, last_follow_time, remark, create_time, update_time, deleted) VALUES
(1, '顾然', '澜海科技', '13900001001', 'guran@lanhai.tech', '官网表单', 2, 3, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), '正在对比三家供应商，关注实施周期', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(2, '马骁', '拓维工业', '13900001002', 'maxiao@tuowei.cn', '市场活动', 1, 4, NULL, NULL, '展会扫码线索，待首次联系', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(3, '林悦', '星野教育', '13900001003', 'linyue@xingye.edu', '社交媒体', 2, 4, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), '关注招生线索管理与转化分析', DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(4, '何军', '中科智造', '13900001004', 'hejun@zhongke.cn', '电话营销', 2, 3, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), '工厂数字化改造，需求较明确', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(5, '苏晴', '蓝湖资本', '13900001005', 'suqing@bluelake.com', '老客户转介绍', 3, 3, 2, DATE_SUB(NOW(), INTERVAL 55 DAY), '已转化为客户：云启信息', DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 55 DAY), 0),
(6, '董强', '恒信建材', '13900001006', 'dongqiang@hengxin.cn', '渠道合作', 1, 2, NULL, NULL, '合作伙伴推荐，待分配跟进', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(7, '蒋芸', '瑞康药业', '13900001007', 'jiangyun@ruikang.com', '市场活动', 3, 2, 5, DATE_SUB(NOW(), INTERVAL 85 DAY), '已转化为客户：蓝湾生物', DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_SUB(NOW(), INTERVAL 85 DAY), 0),
(8, '罗成', '极光传媒', '13900001008', 'luocheng@aurora-media.cn', '官网表单', 2, 4, NULL, DATE_SUB(NOW(), INTERVAL 4 DAY), '需要内容资产管理与投放分析', DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(9, '魏然', '云图数据', '13900001009', 'weiran@yuntu.com', '社交媒体', 4, 3, NULL, DATE_SUB(NOW(), INTERVAL 30 DAY), '需求与我方产品匹配度低，已丢弃', DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY), 0),
(10, '唐雪', '华光电子', '13900001010', 'tangxue@huaguang.cn', '电话营销', 1, 2, NULL, NULL, '上市公司，关注销售流程规范化', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0);

INSERT IGNORE INTO crm_opportunity (id, name, customer_id, amount, stage, probability, expected_close_date, close_date, owner_id, remark, create_time, update_time, deleted) VALUES
(1, '华腾科技数字化办公平台', 1, 480000.00, 5, 100, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), 2, '一期已签约，含 50 个许可证', DATE_SUB(NOW(), INTERVAL 80 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY), 0),
(2, '华腾科技年度运维服务', 1, 120000.00, 4, 80, DATE_ADD(CURDATE(), INTERVAL 25 DAY), NULL, 2, '续约合同，商务谈判中', DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(3, '云启信息数据中台项目', 2, 860000.00, 5, 100, DATE_SUB(CURDATE(), INTERVAL 45 DAY), DATE_SUB(CURDATE(), INTERVAL 45 DAY), 3, '标杆项目，已进入交付阶段', DATE_SUB(NOW(), INTERVAL 150 DAY), DATE_SUB(NOW(), INTERVAL 45 DAY), 0),
(4, '云启信息安全合规升级', 2, 220000.00, 3, 60, DATE_ADD(CURDATE(), INTERVAL 40 DAY), NULL, 3, '等保合规驱动的二期需求', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(5, '恒远制造 MES 系统', 3, 1560000.00, 4, 80, DATE_ADD(CURDATE(), INTERVAL 30 DAY), NULL, 3, '智能制造核心项目，竞争对手 2 家', DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(6, '星联传媒内容管理平台', 4, 360000.00, 2, 40, DATE_ADD(CURDATE(), INTERVAL 70 DAY), NULL, 4, '需要与现有 CMS 深度集成', DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(7, '蓝湾生物实验室 LIMS 二期', 5, 980000.00, 3, 60, DATE_ADD(CURDATE(), INTERVAL 50 DAY), NULL, 2, '二期范围包含样本库与质量追溯', DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(8, '金桥物流调度可视化', 7, 420000.00, 5, 100, DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_SUB(CURDATE(), INTERVAL 60 DAY), 3, '一期验收通过，客户满意度高', DATE_SUB(NOW(), INTERVAL 110 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY), 0),
(9, '极目智能客户运营系统', 8, 610000.00, 2, 40, DATE_ADD(CURDATE(), INTERVAL 60 DAY), NULL, 4, 'AI 外呼与客户分层运营', DATE_SUB(NOW(), INTERVAL 25 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(10, '山海能源智慧巡检平台', 9, 730000.00, 1, 20, DATE_ADD(CURDATE(), INTERVAL 90 DAY), NULL, 2, '集团级项目，尚在供应商初筛', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), 0),
(11, '澄明医疗经销商管理系统', 10, 280000.00, 6, 0, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 30 DAY), 3, '预算不足，本期放弃', DATE_SUB(NOW(), INTERVAL 70 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY), 0),
(12, '拾光新零售会员营销平台', 12, 190000.00, 1, 20, DATE_ADD(CURDATE(), INTERVAL 45 DAY), NULL, 3, '试用账号已开通，待评估', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(13, '新程汽车供应链协同平台', 14, 520000.00, 5, 100, DATE_SUB(CURDATE(), INTERVAL 8 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 2, '已签约并启动实施', DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(14, '漫游文旅景区票务系统', 11, 260000.00, 3, 60, DATE_ADD(CURDATE(), INTERVAL 35 DAY), NULL, 4, '景区票务与渠道分销一体化', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), 0);

INSERT IGNORE INTO crm_contract (id, contract_no, name, customer_id, opportunity_id, amount, sign_date, start_date, end_date, status, owner_id, remark, create_time, update_time, deleted) VALUES
(1, 'HT-2026-0001', '华腾科技数字化办公平台建设合同', 1, 1, 480000.00, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 70 DAY), 3, 2, '首款 40%，尾款验收后支付', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY), 0),
(2, 'HT-2026-0002', '云启数据中台项目服务合同', 2, 3, 860000.00, DATE_SUB(CURDATE(), INTERVAL 45 DAY), DATE_SUB(CURDATE(), INTERVAL 45 DAY), DATE_ADD(CURDATE(), INTERVAL 45 DAY), 4, 3, '分两期回款，已全部结清', DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 46 DAY), 0),
(3, 'HT-2026-0003', '金桥物流调度可视化系统合同', 7, 8, 420000.00, DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 4, 3, '项目验收完成', DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(4, 'HT-2026-0004', '新程汽车供应链协同平台合同', 14, 13, 520000.00, DATE_SUB(CURDATE(), INTERVAL 8 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY), DATE_ADD(CURDATE(), INTERVAL 82 DAY), 3, 2, '分两期回款', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), 0),
(5, 'HT-2025-0088', '蓝湾生物实验室 LIMS 一期合同', 5, NULL, 380000.00, DATE_SUB(CURDATE(), INTERVAL 100 DAY), DATE_SUB(CURDATE(), INTERVAL 100 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 4, 2, '一期已验收，二期商机跟进中', DATE_SUB(NOW(), INTERVAL 100 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY), 0),
(6, 'HT-2026-0005', '恒远制造 MES 预研服务合同', 3, NULL, 80000.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 100 DAY), 2, 3, '预研服务，待客户盖章', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0);

INSERT IGNORE INTO crm_payment (id, contract_id, plan_date, amount, pay_date, status, method, owner_id, remark, create_time, update_time, deleted) VALUES
(1, 1, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 192000.00, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 2, 1, 2, '首付款', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(2, 1, DATE_ADD(CURDATE(), INTERVAL 40 DAY), 288000.00, NULL, 1, NULL, 2, '尾款，验收后支付', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY), 0),
(3, 2, DATE_SUB(CURDATE(), INTERVAL 40 DAY), 430000.00, DATE_SUB(CURDATE(), INTERVAL 40 DAY), 2, 1, 3, '第一期回款', DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY), 0),
(4, 2, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 430000.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, 1, 3, '第二期回款', DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(5, 3, DATE_SUB(CURDATE(), INTERVAL 55 DAY), 420000.00, DATE_SUB(CURDATE(), INTERVAL 55 DAY), 2, 1, 3, '一次性回款', DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 55 DAY), 0),
(6, 4, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 260000.00, NULL, 1, NULL, 2, '首期回款', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), 0),
(7, 4, DATE_ADD(CURDATE(), INTERVAL 60 DAY), 260000.00, NULL, 1, NULL, 2, '验收款', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), 0),
(8, 5, DATE_SUB(CURDATE(), INTERVAL 90 DAY), 380000.00, DATE_SUB(CURDATE(), INTERVAL 90 DAY), 2, 1, 2, '一期合同款', DATE_SUB(NOW(), INTERVAL 100 DAY), DATE_SUB(NOW(), INTERVAL 90 DAY), 0),
(9, 6, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 80000.00, NULL, 1, NULL, 3, '预研款已逾期，待客户确认', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0);

INSERT IGNORE INTO crm_followup (id, customer_id, lead_id, opportunity_id, type, content, next_time, owner_id, create_time, update_time, deleted) VALUES
(1, 1, NULL, NULL, 1, '电话沟通年度框架续签方案，客户希望增加数据看板模块。', DATE_ADD(NOW(), INTERVAL 2 DAY), 2, DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 6 HOUR), 0),
(2, 1, NULL, NULL, 5, '与张伟、李娜线上评审第二阶段实施计划，确认交付里程碑。', DATE_ADD(NOW(), INTERVAL 7 DAY), 2, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(3, 2, NULL, NULL, 2, '上门拜访 CIO 王强，介绍数据中台标杆案例。', DATE_ADD(NOW(), INTERVAL 3 DAY), 3, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(4, 2, NULL, NULL, 4, '发送数据治理白皮书与报价单，等待技术委员会反馈。', NULL, 3, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(5, 3, NULL, NULL, 2, '现场调研产线，MES 项目进入商务谈判阶段。', DATE_ADD(NOW(), INTERVAL 1 DAY), 3, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(6, 4, NULL, NULL, 3, '微信沟通内容管理平台需求，客户关注与现有 CMS 的集成。', DATE_ADD(NOW(), INTERVAL 5 DAY), 4, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(7, 5, NULL, NULL, 5, 'LIMS 二期需求研讨会，初步预算约 60 万。', DATE_ADD(NOW(), INTERVAL 4 DAY), 2, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
(8, 7, NULL, NULL, 1, '回访系统使用情况，调度可视化运行稳定。', NULL, 3, DATE_SUB(NOW(), INTERVAL 8 HOUR), DATE_SUB(NOW(), INTERVAL 8 HOUR), 0),
(9, 8, NULL, NULL, 4, '发送 AI 客户运营方案，已读未回复，计划周五再跟进。', DATE_ADD(NOW(), INTERVAL 2 DAY), 4, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 0),
(10, 9, NULL, NULL, 1, '电话初访，确认 2026 年数字化预算及决策链。', DATE_ADD(NOW(), INTERVAL 6 DAY), 2, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), 0),
(11, 10, NULL, NULL, 2, '拜访供应链总监郑爽，经销商管理系统需求明确。', DATE_ADD(NOW(), INTERVAL 2 DAY), 3, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
(12, 11, NULL, NULL, 2, '景区票务系统方案宣讲，客户反馈积极。', DATE_ADD(NOW(), INTERVAL 8 DAY), 4, DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), 0),
(13, 12, NULL, NULL, 1, '电话确认会员营销平台试用账号开通。', DATE_ADD(NOW(), INTERVAL 1 DAY), 3, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(14, 14, NULL, NULL, 5, '供应链协同项目启动会，双方项目组已组建。', DATE_ADD(NOW(), INTERVAL 3 DAY), 2, DATE_SUB(NOW(), INTERVAL 12 HOUR), DATE_SUB(NOW(), INTERVAL 12 HOUR), 0),
(15, NULL, 2, NULL, 1, '首次电话沟通，客户正在选型，约定下周演示。', DATE_ADD(NOW(), INTERVAL 3 DAY), 4, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
(16, NULL, 4, NULL, 3, '添加微信并发送产品资料。', DATE_ADD(NOW(), INTERVAL 2 DAY), 3, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0),
(17, 6, NULL, NULL, 4, '发送续约方案，客户表示预算冻结，明年 Q1 再看。', DATE_ADD(NOW(), INTERVAL 30 DAY), 4, DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY), 0),
(18, 13, NULL, NULL, 2, '设计院数字化需求调研，采购流程较长。', DATE_ADD(NOW(), INTERVAL 15 DAY), 4, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY), 0);