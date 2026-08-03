/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

/*-----------------------------------------------------------------------------------------------------------------
NOTE: The functions in this file are used by GraalShowdownService, the default Showdown environment for Cobblemon.

Mega Showdown overlay for Cobblemon 1.5.2: everything above the "MEGA SHOWDOWN" banner is verbatim Cobblemon 1.5.2
`showdown/index.js`. GraalShowdownService resolves those globals by name (startBattle, sendBattleMessage,
getCobbledMoves, getCobbledAbilityIds, getCobbledItemIds, receiveSpeciesData, afterCobbledSpeciesInit,
receiveBagItemData), so none of them may be removed or renamed. Everything below the banner is Mega Showdown's
own datapack bridge.
-----------------------------------------------------------------------------------------------------------------*/

// eslint-disable-next-line strict
const BS = require('./sim/battle-stream');
const Dex = require('./sim/dex').Dex;

const battleMap = new Map();
const cobbledModId = 'cobblemon';
const CobblemonCache = require("./sim/cobblemon-cache");
const BagItems = require("./sim/bag-items");

function startBattle(graalShowdown, battleId, requestMessages) {
	const battleStream = new BS.BattleStream();
	battleMap.set(battleId, battleStream);

	// Join messages with new line
	try {
		for (const element of requestMessages) {
			battleStream.write(element);
		}
	} catch (err) {
		graalShowdown.log(err.stack);
	}

	// Any battle output then gets written to the execution helper logging mechanism
	(async () => {
		for await (const output of battleStream) {
			graalShowdown.sendFromShowdown(battleId, output);
		}
	})();
}

function sendBattleMessage(battleId, messages) {
	const battleStream = battleMap.get(battleId);
	for (const element of messages) {
		battleStream.write(element);
	}
}

function getCobbledMoves() {
	return JSON.stringify(Dex.mod(cobbledModId).moves.all());
}

function getCobbledAbilityIds() {
	return JSON.stringify(Dex.mod(cobbledModId).abilities.all().map(ability => ability.id));
}

function getCobbledItemIds() {
	return JSON.stringify(Dex.mod(cobbledModId).items.all().map(item => item.id));
}

function receiveSpeciesData(speciesArray) {
	CobblemonCache.resetSpecies();
	speciesArray.forEach((speciesJson) => {
		const speciesData = JSON.parse(speciesJson);
		CobblemonCache.registerSpecies(speciesData);
	});
}

function afterCobbledSpeciesInit() {
	Dex.modsLoaded = false;
	Dex.includeMods();
}

function receiveBagItemData(itemId, bagItem) {
	BagItems.set(itemId, eval(`(${bagItem})`));
}

/*-----------------------------------------------------------------------------------------------------------------
MEGA SHOWDOWN

The mod's datapack loaders resolve these globals by name and call them with no null check, so every function the
Java side looks up must exist here. Call sites:
  receiveHeldItemData    <- datapack/showdown/HeldItems.java
  receiveMoveData        <- datapack/showdown/Moves.java
  receiveAbilityData     <- datapack/showdown/Abilities.java
  receiveConditionData   <- datapack/showdown/Conditions.java
  receiveTypeChartData   <- datapack/showdown/TypeCharts.java
  receiveScriptData      <- datapack/showdown/Scripts.java
  receiveCustomGmaxMove  <- MegaShowdownFabric.java
-----------------------------------------------------------------------------------------------------------------*/

const battleActions = require("./sim/battle-actions");
const items = require("./data/mods/cobblemon/items");
const conditions = require("./data/mods/cobblemon/conditions");
const typechart = require("./data/mods/cobblemon/typechart");
const scripts = require("./data/mods/cobblemon/scripts");
const moves = require("./data/mods/cobblemon/moves");
const abilities = require("./data/mods/cobblemon/abilities");

function receiveCustomGmaxMove(pokemonId, moveId) {
	battleActions.gmaxMap[pokemonId] = moveId;
}

function receiveNewTypeData(type, max, z) {
	battleActions.MAX_MOVES[type] = max;
	battleActions.Z_MOVES[type] = z;
}

function receiveConditionData(conditionId, conditionData) {
	conditions.Conditions[conditionId] = eval(`(${conditionData})`);
}

function receiveTypeChartData(typeChartId, typeChartData) {
	const parsed = typeof typeChartData === "string" ? eval(`(${typeChartData})`) : typeChartData;

	// Ensure base object exists
	if (!typechart.TypeChart[typeChartId]) {
		typechart.TypeChart[typeChartId] = {};
	}

	const existing = typechart.TypeChart[typeChartId];

	typechart.TypeChart[typeChartId] = {
		...existing,

		// merge damageTaken instead of replacing it
		damageTaken: {
			...(existing.damageTaken ?? {}),
			...(parsed.damageTaken ?? {}),
		},

		// merge other fields normally
		HPivs: {
			...(existing.HPivs ?? {}),
			...(parsed.HPivs ?? {}),
		},

		HPdvs: {
			...(existing.HPdvs ?? {}),
			...(parsed.HPdvs ?? {}),
		},
	};
}

function receiveScriptData(scriptId, scriptData) {
	const newFunctions = eval(`(${scriptData})`);
	if (!scripts.Scripts[scriptId]) scripts.Scripts[scriptId] = {};
	Object.assign(scripts.Scripts[scriptId], newFunctions);
}

function receiveHeldItemData(itemId, itemData) {
	items.Items[itemId] = eval(`(${itemData})`);
}

function receiveMoveData(moveId, moveData) {
	moves.Moves[moveId] = eval(`(${moveData})`);
	return JSON.stringify(moves.Moves[moveId]);
}

function receiveAbilityData(abilityId, abilityData) {
	abilities.Abilities[abilityId] = eval(`(${abilityData})`);
}
