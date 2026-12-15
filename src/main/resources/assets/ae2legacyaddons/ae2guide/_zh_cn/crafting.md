---
navigation:
  title: MEGA自动合成
  icon: 256m_crafting_storage
  parent: mega_cells.md
  position: 020
categories:
  - megacells
item_ids:
  - mega_crafting_unit
  - 1m_crafting_storage
  - 4m_crafting_storage
  - 16m_crafting_storage
  - 64m_crafting_storage
  - 256m_crafting_storage
  - mega_crafting_accelerator
  - mega_crafting_monitor
  - mega_pattern_provider
  - cable_mega_pattern_provider
  - mega_molecular_assembler
---

# MEGA元件：自动合成

<GameScene zoom="6" background="transparent">
  <ImportStructure src="assets/assemblies/crafting_cpu.snbt" />
  <IsometricCamera yaw="195" pitch="10" />
</GameScene>

## MEGA[合成CPU](ae2:items-blocks-machines/crafting_cpu_multiblock.md)

<Row>
  <BlockImage id="mega_crafting_unit" scale="4" />
  <BlockImage id="1m_crafting_storage" scale="4" />
  <BlockImage id="4m_crafting_storage" scale="4" />
  <BlockImage id="16m_crafting_storage" scale="4" />
  <BlockImage id="64m_crafting_storage" scale="4" />
  <BlockImage id="256m_crafting_storage" scale="4" />
</Row>

与存储元件一样，MEGA还添加了可供合成CPU使用的高等级存储方案。不过，为协调它们强大的能力，这些方案需要专用版本的
<ItemLink id="ae2:crafting_unit" />。此类设备极大的存储空间足够轻松处理极大的合成任务，它们漆黑的外观更是*酷到爆炸*。

<RecipeFor id="mega_crafting_unit" />
<RecipeFor id="1m_crafting_storage" />
<RecipeFor id="4m_crafting_storage" />
<RecipeFor id="16m_crafting_storage" />
<RecipeFor id="64m_crafting_storage" />
<RecipeFor id="256m_crafting_storage" />

作为附赠，MEGA添加了MEGA版本的<ItemLink id="ae2:crafting_accelerator" />。每个并行处理单元带来的新并行线程不只一个，而是
足足*四*个。

<BlockImage id="mega_crafting_accelerator" scale="4" />
<RecipeFor id="mega_crafting_accelerator" />

而也是为了补齐全套，MEGA同样添加了MEGA版本的<ItemLink id="ae2:crafting_monitor" />。它的功能和标准的监控器没有区别，不过
它确实可以作为先前所提设备的补充，能保证外观风格一致——整个CPU多方块都是时髦的漆黑。

<BlockImage id="mega_crafting_monitor" scale="4" />
<RecipeFor id="mega_crafting_monitor" />

## MEGA样板供应器

<Row>
  <BlockImage id="mega_pattern_provider" scale="4" />
  <GameScene zoom="4" background="transparent">
    <ImportStructure src="assets/assemblies/cable_mega_pattern_provider.snbt" />
  </GameScene>
</Row>

**MEGA样板供应器**可协同<ItemLink id="ae2:pattern_provider" />运作；同时，为顺应提供大容量好用AE2设备的潮流，它的样板容量
是标准供应器的两倍，也即可存储并处理18个样板。与标准供应器一样，它接受任何种类的
[样板](ae2:items-blocks-machines/patterns.md)，包括供<ItemLink id="ae2:molecular_assembler" />使用的合成样板。

<Row>
  <RecipeFor id="mega_pattern_provider" />
  <RecipeFor id="cable_mega_pattern_provider" />
</Row>

## MEGA分子装配室

<BlockImage id="mega_molecular_assembler" scale="4" />

**MEGA分子装配室**的工作方式与<ItemLink id="ae2:molecular_assembler" />相同，但能*同时*进行四项合成任务，每项任务的速度与普通装配室相同。
它只接受相邻[样板供应器](ae2:items-blocks-machines/pattern_provider.md)发来的任务，因此没有放置样板的槽位；它的界面一次显示一项任务，可用按钮切换。
最多5张<ItemLink id="ae2:speed_card" />可加速所有任务，每项任务消耗的能量与普通装配室相同。

<RecipeFor id="mega_molecular_assembler" />
