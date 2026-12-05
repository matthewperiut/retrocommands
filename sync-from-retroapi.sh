#!/bin/sh
# Copies the command system out of a RetroAPI checkout, byte for byte. Everything under
# src/main/java is RetroAPI's and is overwritten; the reduced stand-ins for the parts of
# RetroAPI that commands merely touch live in src/shim/java and are ours.
#   usage: ./sync-from-retroapi.sh ../retroapi
set -eu
R="${1:?path to a RetroAPI checkout}/src/main"
J=src/main/java
rm -rf "$J/com"
mkdir -p "$J/com/periut/retroapi"
cp -r "$R/java/com/mojang" "$J/com/"
cp -r "$R/java/com/periut/retrocommands" "$J/com/periut/"
for d in commands text; do cp -r "$R/java/com/periut/retroapi/$d" "$J/com/periut/retroapi/"; done
for f in \
	mixin/commands \
	mixin/entity/EntityRegistryAccessor.java \
	client/gui/RetroClipboard.java client/gui/RetroKeys.java client/gui/RetroTextDrawer.java client/gui/RetroTextField.java \
	register/item/ObtainableItems.java \
	gamemode/RetroGameMode.java gamerule/RetroGameRule.java \
	dimension/DimensionRegistration.java \
	entity/EntityRegistration.java entity/client/EntityFactory.java entity/client/MobFactory.java entity/client/SimpleEntityFactory.java \
	registry/BlockRegistration.java registry/ItemRegistration.java
do
	mkdir -p "$J/com/periut/retroapi/$(dirname "$f")"
	cp -r "$R/java/com/periut/retroapi/$f" "$J/com/periut/retroapi/$f"
done
# Commands that only make sense with the rest of RetroAPI behind them; src/shim has empty versions.
for c in GameModeCommand FlyCommand GameRuleCommand NoclipCommand; do
	rm "$J/com/periut/retroapi/commands/builtin/$c.java"
done
# Flight is RetroAPI's too, so the mixins that move a flying player have nothing to do here.
rm "$J/com/periut/retroapi/mixin/commands/feature/NoclipMovementMixin.java" \
	"$J/com/periut/retroapi/mixin/commands/client/NoclipScrollMixin.java"
# RetroAPI keeps its StationAPI code in a separate module.
mkdir -p "$J/com/periut/retroapi/stationapi"
cp "$R/../../stationapi/src/main/java/com/periut/retroapi/stationapi/StationDimensionBridge.java" "$J/com/periut/retroapi/stationapi/"
cp "$R/resources/retroapi.accesswidener" src/main/resources/retrocommands.accesswidener
