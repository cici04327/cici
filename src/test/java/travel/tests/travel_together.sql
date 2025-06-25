/*
 Navicat Premium Data Transfer

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : localhost:3306
 Source Schema         : travel_together

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 12/06/2025 20:27:53
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `comment_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `invitation_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_date` datetime NULL DEFAULT NULL,
  `likes` int NULL DEFAULT NULL,
  PRIMARY KEY (`comment_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES ('1328d32b-07f8-448c-bd93-799c15454277', 'd79c39fe-3bf9-4439-9cdc-acf06b80162b', 'jerry', '三亚是个好地方', '2024-12-11 21:05:39', 10);
INSERT INTO `comment` VALUES ('20363f06-b8d9-4890-9694-30ec0828ceee', '940c0937-6034-450a-a9c3-d6c4657e9bdf', 'jerry', '我要报名', '2024-12-13 14:01:35', 1);
INSERT INTO `comment` VALUES ('283ae40d-a7fd-4686-84e8-a7c3faae30d3', '3c9338f1-c311-4bce-90ea-977df3854d94', 'jay', '天津是一座美丽的城市', '2024-12-13 14:15:50', 1);
INSERT INTO `comment` VALUES ('7a584009-bd5c-4eb7-82d9-22d48e58f7f6', '940c0937-6034-450a-a9c3-d6c4657e9bdf', 'jerry', '白云山', '2024-12-13 16:00:57', 1);
INSERT INTO `comment` VALUES ('afb553f8-80fe-48b6-afb5-1e834babc5e2', '22c6e9bd-d42e-424a-baed-16b68a2ffb92', 'jerry', '故宫给我留下很深的印象', '2024-12-11 21:20:02', 2);
INSERT INTO `comment` VALUES ('ca1b3d4b-eadc-4c19-b403-37a721dd5701', '3f01d802-0781-422a-bceb-5ae045911f34', 'Tom', '我要报名', '2024-12-12 19:19:42', 1);

-- ----------------------------
-- Table structure for invitation
-- ----------------------------
DROP TABLE IF EXISTS `invitation`;
CREATE TABLE `invitation`  (
  `id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `start_Date` date NULL DEFAULT NULL,
  `end_Date` date NULL DEFAULT NULL,
  `number` int NULL DEFAULT NULL,
  `user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `deadline` date NULL DEFAULT NULL,
  `percent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `registered` int NULL DEFAULT NULL,
  `attachment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_date` date NULL DEFAULT NULL,
  `likes` int NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of invitation
-- ----------------------------
INSERT INTO `invitation` VALUES ('02948a6a-cda0-4be7-a0e5-d734a860ea25', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-24', '2024-12-30', 10, '1', '2024-12-22', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('0a41044c-8d80-49bb-8ebd-3f970a43f225', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-22', '2024-12-30', 10, '1', '2024-12-20', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('2', 'cc', 'jj', '2024-12-24', '2024-12-30', 10, '1', '2024-12-22', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('2e3a28f8-5e90-4de9-a6a4-930a1923f9af', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 0, '0adda72a0aea4d5f9818afa4b4ecea71', NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('36403e1d-5c47-48e9-b1bc-8abedaf134a5', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-22', '2024-12-30', 10, '1', '2024-12-20', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('3c9338f1-c311-4bce-90ea-977df3854d94', '天津三日游', '漫步在天津的街头巷尾，感受这座城市的独特魅力与风情。', '2024-11-23', '2024-11-25', 5, 'Tom', '2024-11-22', '20.00%', 1, '91ea6f5f95a34a0594413c41d632183f', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\天津.jpg', '2024-11-18', 124, 'approved');
INSERT INTO `invitation` VALUES ('3f01d802-0781-422a-bceb-5ae045911f34', '大理之行', '在大理的柔美夜色中，品味民俗风情，享受慢生活的美好，让身心得到全面放松。', '2024-12-18', '2024-12-22', 7, 'jerry', '2024-12-17', '14.29%', 1, '296cc32934a547aea468b5143df112a2', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\大理.jpg', '2024-12-11', 235, 'approved');
INSERT INTO `invitation` VALUES ('3f3dd971-2a0f-4a86-88a2-0c6bab10bca7', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('8bf01e47-bafc-40ab-bed3-52c6f6fa49bd', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 1, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('940c0937-6034-450a-a9c3-d6c4657e9bdf', '广州白云山', '本周末组织徒步白云山活动，欢迎喜欢户外运动的小伙伴参加！这是一次很好的机会认新朋友，一起享受大自然的美景。请准备好徒步装备，带足饮用水。', '2024-12-16', '2024-12-18', 10, 'Tom', '2024-12-15', '10.00%', 1, '2c1f60a4d721423e8b97d75568906a64', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\白云山.jpg', '2024-12-13', NULL, 'approved');
INSERT INTO `invitation` VALUES ('b03f5b3c-89b3-4eed-aa83-9d5c6d9f84ff', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2024-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('ba8e69b9-228d-417f-b4a5-3bfeb46029d6', '国庆节九寨沟七日游', '九寨沟是世界自然遗产......', '2024-10-01', '2024-10-07', 10, 'jerry', '2024-09-30', '20.00%', 2, NULL, 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\九寨沟.jpeg', '2024-09-20', 234, 'pending');
INSERT INTO `invitation` VALUES ('bbd8f3e3-3859-47c7-8730-b3908eab6c4d', '泰山一日游', '泰山。。。。。', '2024-12-15', '2024-12-31', 10, 'Tom', '2024-12-31', '0.00%', 0, '12e259cbfb974692a4b1b81c363f8727', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\泰山.jpg', '2024-12-13', NULL, 'approved');
INSERT INTO `invitation` VALUES ('c7748cc8-f3d3-4759-b7ac-82175d8f7eba', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-24', '2024-12-30', 10, '1', '2024-12-22', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('cd90eae1-3fb3-440b-9eae-2973f2888536', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('cf31283a-0799-4f01-8344-93e3ec25e9e8', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2024-10-01', '2025-10-07', 10, '1', '2025-09-26', NULL, 0, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `invitation` VALUES ('e47f0e59-425d-4c01-9419-2a4808470f9f', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2024-10-01', '2024-10-07', 10, '1', '2025-09-26', NULL, 0, NULL, NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for invitation_detail
-- ----------------------------
DROP TABLE IF EXISTS `invitation_detail`;
CREATE TABLE `invitation_detail`  (
  `id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `startDate` date NULL DEFAULT NULL,
  `endDate` date NULL DEFAULT NULL,
  `number` int NULL DEFAULT NULL,
  `registered` int NULL DEFAULT NULL,
  `deadline` date NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of invitation_detail
-- ----------------------------
INSERT INTO `invitation_detail` VALUES ('02948a6a-cda0-4be7-a0e5-d734a860ea25', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-24', '2024-12-30', 10, 0, '2024-12-22');
INSERT INTO `invitation_detail` VALUES ('0a41044c-8d80-49bb-8ebd-3f970a43f225', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-22', '2024-12-30', 10, 0, '2024-12-20');
INSERT INTO `invitation_detail` VALUES ('1', '北京故宫游', '故宫有着悠久的历史', '2024-12-12', '2024-12-13', 5, 1, '2024-12-11');
INSERT INTO `invitation_detail` VALUES ('2e3a28f8-5e90-4de9-a6a4-930a1923f9af', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('36403e1d-5c47-48e9-b1bc-8abedaf134a5', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-22', '2024-12-30', 10, 0, '2024-12-20');
INSERT INTO `invitation_detail` VALUES ('3c9338f1-c311-4bce-90ea-977df3854d94', '天津三日游', '天津.......', '2024-11-23', '2024-11-25', 5, 1, '2024-11-22');
INSERT INTO `invitation_detail` VALUES ('3f01d802-0781-422a-bceb-5ae045911f34', '大理之行', '大理......', '2024-12-18', '2024-12-22', 7, 1, '2024-12-17');
INSERT INTO `invitation_detail` VALUES ('3f3dd971-2a0f-4a86-88a2-0c6bab10bca7', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('5f7dde52-9101-4390-9f1f-711ceddda637', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('8bf01e47-bafc-40ab-bed3-52c6f6fa49bd', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('940c0937-6034-450a-a9c3-d6c4657e9bdf', '广州白云山', '广州市白云山景区，位于广东省广州市白云区广园中路801号， 地处广州市东北部， 总面积为21.8平方千米，属于城市山岳型森林生态风景区。 ', '2024-12-16', '2024-12-18', 10, 1, '2024-12-15');
INSERT INTO `invitation_detail` VALUES ('b03f5b3c-89b3-4eed-aa83-9d5c6d9f84ff', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('ba8e69b9-228d-417f-b4a5-3bfeb46029d6', '国庆节九寨沟七日游', '九寨沟是世界自然遗产......', '2024-10-01', '2024-10-07', 10, 2, '2024-09-30');
INSERT INTO `invitation_detail` VALUES ('bbd8f3e3-3859-47c7-8730-b3908eab6c4d', '泰山一日游', '泰山。。。。。', '2024-12-15', '2024-12-16', 10, 0, '2024-12-14');
INSERT INTO `invitation_detail` VALUES ('c7748cc8-f3d3-4759-b7ac-82175d8f7eba', '天津五大道三日游', '天津是最好的，煎饼果子是最好吃的', '2024-12-24', '2024-12-30', 10, 0, '2024-12-22');
INSERT INTO `invitation_detail` VALUES ('cd90eae1-3fb3-440b-9eae-2973f2888536', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('cf31283a-0799-4f01-8344-93e3ec25e9e8', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');
INSERT INTO `invitation_detail` VALUES ('d79c39fe-3bf9-4439-9cdc-acf06b80162b', '三亚游', '三亚气候适宜......', '2024-12-19', '2024-12-21', 10, 1, '2024-12-18');
INSERT INTO `invitation_detail` VALUES ('e47f0e59-425d-4c01-9419-2a4808470f9f', '国庆节九寨沟七日游', '九寨沟是我国自然遗产....', '2025-10-01', '2025-10-07', 10, 0, '2025-09-26');

-- ----------------------------
-- Table structure for invitation_list
-- ----------------------------
DROP TABLE IF EXISTS `invitation_list`;
CREATE TABLE `invitation_list`  (
  `id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `createDate` date NULL DEFAULT NULL,
  `user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `percent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of invitation_list
-- ----------------------------
INSERT INTO `invitation_list` VALUES ('02948a6a-cda0-4be7-a0e5-d734a860ea25', '天津五大道三日游', '2024-12-24', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('0a41044c-8d80-49bb-8ebd-3f970a43f225', '天津五大道三日游', '2024-12-21', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('1', '北京故宫游', '2024-12-09', 'jerry', '20.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\故宫.jpg', '第一束刺眼的阳光自云端透出，如渐渐褪色的阴影般，宫灯从后宫渐渐黑了整个宫廷，衣袂飞舞的舞姬消失在晨雾中，满朝文武融化于朝露中，连座上英明的帝王，也褪在暗了的明黄龙椅上……大清夜宴，如同刚开始一般，无声无息的溶于渐而逼近的朝霞中。故宫迎来了它的清晨。', 'approved');
INSERT INTO `invitation_list` VALUES ('2e3a28f8-5e90-4de9-a6a4-930a1923f9af', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('36403e1d-5c47-48e9-b1bc-8abedaf134a5', '天津五大道三日游', '2024-12-22', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('3c9338f1-c311-4bce-90ea-977df3854d94', '天津三日游', '2024-11-15', 'Tom', '20.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\天津.jpg', '漫步在天津的街头巷尾，感受这座城市的独特魅力与风情。', 'approved');
INSERT INTO `invitation_list` VALUES ('3f01d802-0781-422a-bceb-5ae045911f34', '大理之行', '2024-12-09', 'jerry', '14.29%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\大理.jpg', '在大理的柔美夜色中，品味民俗风情，享受慢生活的美好，让身心得到全面放松。', 'approved');
INSERT INTO `invitation_list` VALUES ('3f3dd971-2a0f-4a86-88a2-0c6bab10bca7', '国庆节九寨沟七日游', '2024-12-20', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('5f7dde52-9101-4390-9f1f-711ceddda637', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('8bf01e47-bafc-40ab-bed3-52c6f6fa49bd', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('940c0937-6034-450a-a9c3-d6c4657e9bdf', '广州白云山', '2024-12-13', 'Tom', '10.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\白云山.jpg', '本周末组织徒步白云山活动，欢迎喜欢户外运动的小伙伴参加！这是一次很好的机会认新朋友，一起享受大自然的美景。请准备好徒步装备，带足饮用水。', 'approved');
INSERT INTO `invitation_list` VALUES ('b03f5b3c-89b3-4eed-aa83-9d5c6d9f84ff', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('ba8e69b9-228d-417f-b4a5-3bfeb46029d6', '国庆节九寨沟七日游', '2024-09-15', 'jerry', '20.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\九寨沟.jpeg', '九寨沟是世界自然遗产......', 'pending');
INSERT INTO `invitation_list` VALUES ('bbd8f3e3-3859-47c7-8730-b3908eab6c4d', '泰山一日游', '2024-12-13', 'Tom', '0.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\泰山.jpg', '泰山。。。。。', 'approved');
INSERT INTO `invitation_list` VALUES ('c7748cc8-f3d3-4759-b7ac-82175d8f7eba', '天津五大道三日游', '2024-12-24', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('cd90eae1-3fb3-440b-9eae-2973f2888536', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('cf31283a-0799-4f01-8344-93e3ec25e9e8', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);
INSERT INTO `invitation_list` VALUES ('d79c39fe-3bf9-4439-9cdc-acf06b80162b', 'travel', '2024-12-11', 'jerry', '10.00%', 'D:\\前端实践\\vue-project\\travel-together\\public\\images\\三亚.jpg', '秀丽的三亚，在海南的最南端。那里\"一湾椰影三面海，水琼天碧处处花\"。', 'rejected');
INSERT INTO `invitation_list` VALUES ('e47f0e59-425d-4c01-9419-2a4808470f9f', '国庆节九寨沟七日游', '2024-12-18', '1', NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for participant
-- ----------------------------
DROP TABLE IF EXISTS `participant`;
CREATE TABLE `participant`  (
  `invitationId` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `enroll_date` date NULL DEFAULT NULL,
  `id` int NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status_text` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `uid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of participant
-- ----------------------------
INSERT INTO `participant` VALUES ('bbd8f3e3-3859-47c7-8730-b3908eab6c4d', '1', '2024-12-24', 35, NULL, NULL, NULL);
INSERT INTO `participant` VALUES ('d79c39fe-3bf9-4439-9cdc-acf06b80162b', '1', '2024-12-21', 41, NULL, NULL, NULL);
INSERT INTO `participant` VALUES ('22c6e9bd-d42e-424a-baed-16b68a2ffb92', 'Tom', '2024-12-09', 48, 'passed', '审核通过', '23c843c3-a9e3-44aa-9f6c-b4be18c4d3ee');
INSERT INTO `participant` VALUES ('3c9338f1-c311-4bce-90ea-977df3854d94', 'lily', '2024-11-19', 55, 'passed', '通过', '47510dc1-96fb-47a0-b55e-f4185959c9a7');
INSERT INTO `participant` VALUES ('ba8e69b9-228d-417f-b4a5-3bfeb46029d6', 'Tom', '2024-11-15', 73, 'passed', '通过', '23c843c3-a9e3-44aa-9f6c-b4be18c4d3ee');
INSERT INTO `participant` VALUES ('3f01d802-0781-422a-bceb-5ae045911f34', 'Tom', '2024-12-11', 95, 'passed', '审核通过', '23c843c3-a9e3-44aa-9f6c-b4be18c4d3ee');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phoneNumber` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES ('05894807-8e98-47a7-8b56-c1ef71ad36d9', '1', '123', NULL, NULL);
INSERT INTO `user` VALUES ('23c843c3-a9e3-44aa-9f6c-b4be18c4d3ee', 'Tom', '123', '15566666667', '2030341001@qq.com');
INSERT INTO `user` VALUES ('47510dc1-96fb-47a0-b55e-f4185959c9a7', 'lily', '123', '15566666668', '2030341002@qq.com');
INSERT INTO `user` VALUES ('68fbbb92-57b6-4192-a5ff-24b50de15f66', 'testUser', 'testPassword', NULL, NULL);
INSERT INTO `user` VALUES ('a4ecb117-6619-4ed7-b292-63d5a219d0df', 'jay', '123', '15566666666', '2030341003@qq.com');
INSERT INTO `user` VALUES ('c6796ba3-6d77-4fcf-94c4-7d5f43e7762c', 'jerry', '123', '15566666669', '2030341004@qq.com');

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `uid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `roleName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 'a4ecb117-6619-4ed7-b292-63d5a219d0df', 'admin');
INSERT INTO `user_role` VALUES (2, '23c843c3-a9e3-44aa-9f6c-b4be18c4d3ee', 'user');
INSERT INTO `user_role` VALUES (3, '47510dc1-96fb-47a0-b55e-f4185959c9a7', 'user');
INSERT INTO `user_role` VALUES (4, 'c6796ba3-6d77-4fcf-94c4-7d5f43e7762c', 'user');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phoneNumber` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
