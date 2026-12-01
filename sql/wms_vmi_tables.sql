-- =============================================================================
-- WMS 限制到期 VMI 物料出库 —— Oracle 建表与序列脚本
-- 依据：功能详细设计书_WMS限制到期VMI物料出库
-- 主库：Oracle（wms4）
--
-- 职责边界：
--   WMS 定时同步 SAP ZMMT293 落地本地快照表 wms_vmi_valueless，同步成功后仅针对
--   VMI 子库库存（repertory.erp_storeroom 以 VMI 开头）自动重评锁定状态：
--   物料在快照中同工厂无有效记录（仅删除记录或根本不在 ZMMT293）-> 视为无价值，
--   加锁(ISLOCKED=1)；存在有效记录 -> 有价值，当前锁定的自动解锁(ISLOCKED=0)，
--   并在 wms_vmi_stock_lock 留痕。非 VMI 开头子库一律不处理。无人工解锁入口。
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1. 无价值物料同步表（ZMMT293 本地快照）
-- ---------------------------------------------------------------------------
create table wms_vmi_valueless (
    id            number(19,0)     not null,
    mandt         varchar2(32),
    werks         varchar2(8),
    bukrs         varchar2(8),
    ekorg         varchar2(8),
    matnr         varchar2(32),
    lifnr         varchar2(16),
    infnr         varchar2(16),
    delet_flag    varchar2(2),
    datbi         date,
    datab         date,
    kbetr         number(23,4),
    waers         varchar2(8),
    is_valueless  varchar2(1),
    sync_batch    varchar2(40),
    sync_time     date,
    create_time   date,
    update_time   date,
    constraint pk_wms_vmi_valueless primary key (id)
);
comment on table  wms_vmi_valueless is 'VMI 无价值物料 ZMMT293 同步快照表';
comment on column wms_vmi_valueless.delet_flag   is '删除标记（空=有效，非空=已删除）';
comment on column wms_vmi_valueless.is_valueless is '是否无价值（1=无价值；0=有价值）';
create index idx_vmi_val_uk on wms_vmi_valueless (mandt, werks, bukrs, ekorg, matnr, infnr);
create index idx_vmi_val_batch on wms_vmi_valueless (sync_batch);

-- ---------------------------------------------------------------------------
-- 2. 库存锁定/解锁自动流水表（append-only，同步事务写入，无人工解锁字段）
-- ---------------------------------------------------------------------------
create table wms_vmi_stock_lock (
    id             number(19,0)     not null,
    mandt          varchar2(32),
    werks          varchar2(8),
    matnr          varchar2(32),
    bukrs          varchar2(8),
    ekorg          varchar2(8),
    stock_id       number(19,0),
    quantity       number(18,4),
    lock_status    varchar2(8),
    lock_reason    varchar2(16),
    lock_time      date,
    lock_batch     varchar2(40),
    create_time    date,
    constraint pk_wms_vmi_stock_lock primary key (id)
);
comment on table  wms_vmi_stock_lock is 'VMI 库存锁定/自动解锁流水表（append-only，同步自动写入）';
comment on column wms_vmi_stock_lock.stock_id    is '关联 REPERTORY.REPERTORYID';
comment on column wms_vmi_stock_lock.lock_status is 'LOCKED=加锁；UNLOCKED=自动解锁（恢复有价值）';
comment on column wms_vmi_stock_lock.lock_reason is 'AUTO_VALUELESS=同步自动判定';
create index idx_vmi_lock_stock on wms_vmi_stock_lock (stock_id);
create index idx_vmi_lock_time  on wms_vmi_stock_lock (lock_time);
create index idx_vmi_lock_batch on wms_vmi_stock_lock (lock_batch);

-- ---------------------------------------------------------------------------
-- 3. SAP 同步日志表
-- ---------------------------------------------------------------------------
create table wms_sap_sync_log (
    id            number(19,0)     not null,
    sync_batch    varchar2(40),
    source_table  varchar2(64),
    start_time    date,
    end_time      date,
    source_count  number(12,0),
    insert_count  number(12,0),
    lock_count    number(12,0),
    status        varchar2(16),
    error_msg     clob,
    operator      varchar2(32),
    constraint pk_wms_sap_sync_log primary key (id)
);
comment on table  wms_sap_sync_log is 'SAP ZMMT293 同步日志表';
comment on column wms_sap_sync_log.lock_count is '本次加锁/自动解锁跳变行数';
comment on column wms_sap_sync_log.status is 'RUNNING/SUCCESS/FAILED';
create index idx_vmi_synclog_batch on wms_sap_sync_log (sync_batch);

-- ---------------------------------------------------------------------------
-- 序列
-- ---------------------------------------------------------------------------
create sequence WMS_VMI_VALUELESS_SEQ start with 1 increment by 1 nocache nocycle;
create sequence WMS_VMI_STOCK_LOCK_SEQ start with 1 increment by 1 nocache nocycle;
create sequence WMS_SAP_SYNC_LOG_SEQ   start with 1 increment by 1 nocache nocycle;
