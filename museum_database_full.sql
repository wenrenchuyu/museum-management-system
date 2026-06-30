-- ============================================================================
-- 博物馆文物数字化管理系统 — 完整数据库创建脚本
-- 兼容版本: Oracle 11g Express Edition (XE)
-- 执行方式: 以 SYSTEM 用户登录 SQL Developer，全选→F5 一次性执行
-- 功能: 创建表空间→用户→5张表→序列→触发器→视图→存储过程→数据→授权
-- ============================================================================
--📖 以后每次开机后，在 VS Code 终端中这样启动
-- 打开 VS Code → 打开 C:\Users\13200\Desktop\museum 文件夹 → ctrl+· → 新建终端，输入：
--  1.— 启动后端（不要关）
--  D:\Java_Env\bin\java.exe -jar C:\Users\13200\Desktop\museum\museum-backend\target\museum-backend-1.0.0.jar
--  看到 Started MuseumApplication 就说明好了。

--  2.点终端右上角 ＋ 号开第二个终端 — 启动前端（不要关）
--  $env:PATH = "D:\NodeJS_Env;" + $env:PATH
--  cd museum-frontend
--  npm run dev
--  看到 Local: http://localhost:5173/ 就说明好了。浏览器打开
-- ============================================================================
-- ===== 第1步：创建表空间 =====
CREATE TABLESPACE museum_space
    DATAFILE 'D:\Oraclexe\app\oracle\oradata\XE\museum_space.dbf'
    SIZE 100M
    AUTOEXTEND ON NEXT 10M
    MAXSIZE UNLIMITED
    EXTENT MANAGEMENT LOCAL
    SEGMENT SPACE MANAGEMENT AUTO;

-- ===== 第2步：创建用户 =====
CREATE USER museum_admin IDENTIFIED BY museum_admin123
    DEFAULT TABLESPACE museum_space TEMPORARY TABLESPACE temp;

GRANT DBA TO museum_admin;
GRANT UNLIMITED TABLESPACE TO museum_admin;
GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE SEQUENCE, CREATE TRIGGER, CREATE PROCEDURE TO museum_admin;

CREATE USER reader IDENTIFIED BY reader123
    DEFAULT TABLESPACE museum_space TEMPORARY TABLESPACE temp;

GRANT CREATE SESSION TO reader;

-- ===== 第3步：切换到 museum_admin =====
CONNECT museum_admin/museum_admin123@XE

-- ===== 第4步：创建序列 =====
CREATE SEQUENCE seq_朝代编号   START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_记录流水号 START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_文物编号   START WITH 6 INCREMENT BY 1 NOCACHE NOCYCLE;

-- ===== 第5步：创建5张表 + 所有触发器 =====

-- 5.1 朝代字典
CREATE TABLE 朝代字典 (
    朝代编号      NUMBER(10)       NOT NULL,
    朝代名称      VARCHAR2(50)     NOT NULL,
    起始年份      NUMBER(6)        NOT NULL,
    结束年份      NUMBER(6)        NOT NULL,
    历史意义简述  CLOB,
    CONSTRAINT PK_朝代字典 PRIMARY KEY (朝代编号),
    CONSTRAINT UK_朝代名称 UNIQUE (朝代名称)
);
CREATE OR REPLACE TRIGGER TRG_朝代编号_BI
    BEFORE INSERT ON 朝代字典 FOR EACH ROW
BEGIN
    IF :NEW.朝代编号 IS NULL THEN
        SELECT seq_朝代编号.NEXTVAL INTO :NEW.朝代编号 FROM DUAL;
    END IF;
END;
/

-- 5.2 工作人员
CREATE TABLE 工作人员 (
    员工工号  VARCHAR2(20)  NOT NULL,
    登录账号  VARCHAR2(50)  NOT NULL,
    密码      VARCHAR2(255) NOT NULL,
    真实姓名  VARCHAR2(50)  NOT NULL,
    角色      VARCHAR2(30)  NOT NULL,
    联系方式  VARCHAR2(100),
    CONSTRAINT PK_工作人员 PRIMARY KEY (员工工号),
    CONSTRAINT UK_登录账号 UNIQUE (登录账号)
);

-- 5.3 展厅（含自增触发器）
CREATE TABLE 展厅 (
    展厅编号      VARCHAR2(20)  NOT NULL,
    展厅名称      VARCHAR2(100) NOT NULL,
    所在楼层      NUMBER(3)     NOT NULL,
    面积          NUMBER(10,2),
    负责人工号    VARCHAR2(20)  NOT NULL,
    专属朝代编号  NUMBER(10),
    CONSTRAINT PK_展厅 PRIMARY KEY (展厅编号),
    CONSTRAINT FK_展厅_负责人 FOREIGN KEY (负责人工号) REFERENCES 工作人员(员工工号),
    CONSTRAINT FK_展厅_朝代 FOREIGN KEY (专属朝代编号) REFERENCES 朝代字典(朝代编号)
);
CREATE OR REPLACE TRIGGER TRG_展厅编号_BI
    BEFORE INSERT ON 展厅 FOR EACH ROW
DECLARE
    v_max_num NUMBER;
    v_prefix  VARCHAR2(5);
BEGIN
    IF :NEW.展厅编号 IS NULL AND :NEW.所在楼层 IS NOT NULL THEN
        v_prefix := 'H' || :NEW.所在楼层;
        SELECT NVL(MAX(TO_NUMBER(SUBSTR(展厅编号, LENGTH(v_prefix)+1))), 0) + 1
        INTO v_max_num FROM 展厅 WHERE 展厅编号 LIKE v_prefix || '%';
        :NEW.展厅编号 := v_prefix || LPAD(v_max_num, 2, '0');
    END IF;
END;
/

-- 5.4 文物（含自增触发器）
CREATE TABLE 文物 (
    文物编号          VARCHAR2(30)  NOT NULL,
    文物名称          VARCHAR2(200) NOT NULL,
    类别              VARCHAR2(50),
    发掘来源地        VARCHAR2(200),
    入馆日期          DATE          NOT NULL,
    文物等级          VARCHAR2(20),
    当前状态          VARCHAR2(30)  DEFAULT '正常',
    所属朝代编号      NUMBER(10)    NOT NULL,
    当前所在展厅编号  VARCHAR2(20),
    CONSTRAINT PK_文物 PRIMARY KEY (文物编号),
    CONSTRAINT FK_文物_朝代 FOREIGN KEY (所属朝代编号) REFERENCES 朝代字典(朝代编号),
    CONSTRAINT FK_文物_展厅 FOREIGN KEY (当前所在展厅编号) REFERENCES 展厅(展厅编号)
);
CREATE OR REPLACE TRIGGER TRG_文物编号_BI
    BEFORE INSERT ON 文物 FOR EACH ROW
BEGIN
    IF :NEW.文物编号 IS NULL THEN
        SELECT 'ART-' || LPAD(seq_文物编号.NEXTVAL, 3, '0') INTO :NEW.文物编号 FROM DUAL;
    END IF;
END;
/

-- 5.5 借展与流转记录（含自增触发器 + 归还触发器）
CREATE TABLE 借展与流转记录 (
    记录流水号    NUMBER(18)    NOT NULL,
    文物编号      VARCHAR2(30)  NOT NULL,
    操作员工号    VARCHAR2(20)  NOT NULL,
    操作类型      VARCHAR2(30)  NOT NULL,
    操作时间      DATE          DEFAULT SYSDATE,
    去向借展方    VARCHAR2(200),
    预计归还时间  DATE,
    实际归还时间  DATE,
    备注          CLOB,
    CONSTRAINT PK_借转流转 PRIMARY KEY (记录流水号),
    CONSTRAINT FK_流转_文物 FOREIGN KEY (文物编号) REFERENCES 文物(文物编号),
    CONSTRAINT FK_流转_员工 FOREIGN KEY (操作员工号) REFERENCES 工作人员(员工工号)
);
CREATE OR REPLACE TRIGGER TRG_记录流水号_BI
    BEFORE INSERT ON 借展与流转记录 FOR EACH ROW
BEGIN
    IF :NEW.记录流水号 IS NULL THEN
        SELECT seq_记录流水号.NEXTVAL INTO :NEW.记录流水号 FROM DUAL;
    END IF;
END;
/
CREATE OR REPLACE TRIGGER TRG_RETURN_ARTIFACT
    BEFORE UPDATE OF 实际归还时间 ON 借展与流转记录 FOR EACH ROW
BEGIN
    IF :OLD.实际归还时间 IS NULL AND :NEW.实际归还时间 IS NOT NULL THEN
        UPDATE 文物 SET 当前状态 = '正常' WHERE 文物编号 = :NEW.文物编号;
    END IF;
END;
/

-- ===== 第6步：创建视图 =====
CREATE OR REPLACE VIEW VW_MUSEUM_DASHBOARD AS
SELECT h.展厅编号, h.展厅名称, h.所在楼层, d.朝代名称 AS 专属朝代名称,
       COUNT(a.文物编号) AS 在展文物总数
FROM 展厅 h
LEFT JOIN 朝代字典 d ON h.专属朝代编号 = d.朝代编号
LEFT JOIN 文物 a ON h.展厅编号 = a.当前所在展厅编号 AND a.当前状态 = '正常'
GROUP BY h.展厅编号, h.展厅名称, h.所在楼层, d.朝代名称
ORDER BY h.所在楼层, h.展厅编号;

-- ===== 第7步：创建存储过程 =====
CREATE OR REPLACE PROCEDURE SP_BORROW_ARTIFACT(
    p_文物编号 IN VARCHAR2, p_操作员工号 IN VARCHAR2, p_操作类型 IN VARCHAR2,
    p_去向借展方 IN VARCHAR2, p_预计归还时间 IN DATE, p_备注 IN CLOB DEFAULT NULL,
    p_执行结果 OUT VARCHAR2
) IS
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count FROM 文物 WHERE 文物编号 = p_文物编号;
    IF v_count = 0 THEN p_执行结果 := '失败：文物编号不存在'; RETURN; END IF;
    SELECT COUNT(*) INTO v_count FROM 工作人员 WHERE 员工工号 = p_操作员工号;
    IF v_count = 0 THEN p_执行结果 := '失败：操作员工号不存在'; RETURN; END IF;

    SAVEPOINT sp_borrow_start;
    INSERT INTO 借展与流转记录 (文物编号,操作员工号,操作类型,去向借展方,预计归还时间,操作时间,备注)
    VALUES (p_文物编号,p_操作员工号,p_操作类型,p_去向借展方,p_预计归还时间,SYSDATE,p_备注);

    IF p_操作类型 = '借出' THEN
        UPDATE 文物 SET 当前状态 = '借出' WHERE 文物编号 = p_文物编号;
    ELSIF p_操作类型 = '内部转移' THEN
        UPDATE 文物 SET 当前状态 = '内部转移' WHERE 文物编号 = p_文物编号;
    END IF;
    COMMIT;
    p_执行结果 := '成功：流转记录已创建，文物状态已更新';
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK TO sp_borrow_start;
        p_执行结果 := '失败：事务回滚 — ' || SQLERRM;
END SP_BORROW_ARTIFACT;
/

-- ===== 第8步：插入种子数据 =====

-- 工作人员（2管理员 + 3普通用户）
INSERT INTO 工作人员 VALUES ('A01','admin1','123456','张馆长','museum_admin','13800000001');
INSERT INTO 工作人员 VALUES ('A02','admin2','123456','李主任','museum_admin','13800000002');
INSERT INTO 工作人员 VALUES ('R01','reader1','123456','王研究员','reader','13800000003');
INSERT INTO 工作人员 VALUES ('R02','reader2','123456','赵讲解员','reader','13800000004');
INSERT INTO 工作人员 VALUES ('R03','reader3','123456','陈学生','reader','13800000005');

-- 朝代（21个，按历史顺序）
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'夏',-2070,-1600,'中国历史上第一个世袭制王朝。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'商',-1600,-1046,'有文字可考的第一个王朝。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'周',-1046,-256,'礼乐文明的黄金时代。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'西汉',-202,8,'刘邦建立，武帝时期疆域辽阔。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'新朝',9,23,'王莽篡汉建立的短暂王朝。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'东汉',25,220,'刘秀光武中兴，儒学兴盛。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'三国',220,280,'魏蜀吴三分天下。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'晋',265,420,'士族门阀制度达到顶峰。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'南北朝',420,589,'民族大融合时期。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'隋',581,618,'结束分裂，开创科举。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'唐',618,907,'中国古代最强盛王朝之一。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'五代十国',907,960,'唐宋之间的分裂割据。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'宋',960,1279,'科技与文化高峰。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'辽',907,1125,'契丹族建立的草原帝国。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'西夏',1038,1227,'党项族在西北建立的政权。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'金',1115,1234,'女真族建立的北方政权。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'元',1271,1368,'蒙古族建立的大帝国。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'明',1368,1644,'最后一个汉族大一统王朝。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'清',1636,1912,'最后一个封建王朝。');
INSERT INTO 朝代字典 VALUES (seq_朝代编号.NEXTVAL,'民国',1912,1949,'亚洲第一个民主共和国。');

-- 展厅（3个）
INSERT INTO 展厅 VALUES ('H101','101唐代金银器展厅',1,350.00,'A01',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='唐'));
INSERT INTO 展厅 VALUES ('H201','201宋代瓷器展厅',2,420.00,'A01',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='宋'));
INSERT INTO 展厅 VALUES ('H301','301明代书画展厅',3,380.00,'A02',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='明'));

-- 文物（5件高价值文物）
INSERT INTO 文物 VALUES ('ART-001','鎏金舞马衔杯银壶','金银器','陕西省西安市何家村窖藏',TO_DATE('1970-10-01','YYYY-MM-DD'),'一级','正常',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='唐'),'H101');
INSERT INTO 文物 VALUES ('ART-002','鸳鸯莲瓣纹金碗','金银器','陕西省西安市何家村窖藏',TO_DATE('1970-10-01','YYYY-MM-DD'),'一级','正常',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='唐'),'H101');
INSERT INTO 文物 VALUES ('ART-003','汝窑天青釉洗','瓷器','河南省宝丰县清凉寺汝官窑遗址',TO_DATE('1987-06-15','YYYY-MM-DD'),'一级','正常',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='宋'),'H201');
INSERT INTO 文物 VALUES ('ART-004','哥窑八方贯耳瓶','瓷器','浙江省龙泉市',TO_DATE('1952-03-20','YYYY-MM-DD'),'一级','正常',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='宋'),'H201');
INSERT INTO 文物 VALUES ('ART-005','董其昌仿古山水册页','书画','上海市博物馆旧藏调拨',TO_DATE('1960-05-10','YYYY-MM-DD'),'一级','正常',(SELECT 朝代编号 FROM 朝代字典 WHERE 朝代名称='明'),'H301');

COMMIT;

-- ===== 第9步：给 reader 授权 =====
CONNECT system/你的SYSTEM密码@XE
GRANT SELECT ON museum_admin.朝代字典 TO reader;
GRANT SELECT ON museum_admin.工作人员 TO reader;
GRANT SELECT ON museum_admin.展厅 TO reader;
GRANT SELECT ON museum_admin.文物 TO reader;
GRANT SELECT ON museum_admin.借展与流转记录 TO reader;
GRANT SELECT ON museum_admin.VW_MUSEUM_DASHBOARD TO reader;

-- ===== 完成 =====
-- 验证: 以 museum_admin 连接, 执行 SELECT * FROM VW_MUSEUM_DASHBOARD;


-- 23101120张天童  23101203苟佳豪   23101101边巴顿珠