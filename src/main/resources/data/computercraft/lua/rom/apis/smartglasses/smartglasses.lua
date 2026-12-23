-- Copyright 2026 The authors of AdvancePeripherals
--
-- Licensed under the Apache License, Version 2.0 (the "License");
-- you may not use this file except in compliance with the License.
-- You may obtain a copy of the License at
--
--     http://www.apache.org/licenses/LICENSE-2.0
--
-- Unless required by applicable law or agreed to in writing, software
-- distributed under the License is distributed on an "AS IS" BASIS,
-- WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
-- See the License for the specific language governing permissions and
-- limitations under the License.

local native = smartglasses

---- BEGIN MODULES ----

local MODULES_SIDE = 'back'

local function getModule(name)
	local module = peripheral.call(MODULES_SIDE, 'getModule', name)
	if not module then
		return nil
	end
	return module
end

local function iterModules()
	local moduleNames = peripheral.call(MODULES_SIDE, 'getModules')
	local index = 1
	return function()
		local name = moduleNames[index]
		if not name then
			return nil
		end
		index = index + 1

		local module = assert(getModule(name))
		return name, module
	end
end

local function iterModulesAndAlias()
	local moduleNames = peripheral.call(MODULES_SIDE, 'getModules')
	local lastModule = nil
	local index = 1
	return function()
		if lastModule ~= nil then
			local module = lastModule
			lastModule = nil
			local alias = module.getAlias()
			if alias then
				return alias, module
			end
		end

		local name = moduleNames[index]
		if not name then
			return nil
		end
		index = index + 1

		local module = assert(getModule(name))
		lastModule = module
		return name, module
	end
end

local aliasCache = {}

_ENV.modules = setmetatable({
	_doc = 'this table can be dynamically indexed to get references of current attached modules',
}, {
	__pairs = iterModulesAndAlias,
	__index = function(t, name)
		if type(name) ~= 'string' then
			return nil
		end

		local mapped = aliasCache[name]
		if mapped then
			name = mapped
		end

		local module = getModule(name)
		if module then
			return module
		end

		-- check alias
		for id, module in iterModules() do
			local alias = module.getAlias()
			if alias and name == alias then
				aliasCache[name] = id
				return module
			end
		end
		return nil
	end,
	__newindex = function(t, name)
		error('should not modify smartglasses.modules object', 2)
	end,
	__tostring = function()
		local str = '{'
		local first = true
		for name, module in iterModules() do
			if first then
				first = false
				str = str .. '\n'
			end
			str = str .. ' ["' .. name .. '"'
			local alias = module.getAlias()
			if alias then
				str = str .. ' aka "' .. alias .. '"'
			end
			str = str .. '] = <module>,\n'
		end
		str = str .. '}'
		return str
	end,
})

---- END MODULES ----

---- BEGIN SMARTCHEST ----

local function createHand(index)
	local hand = {}

	function hand.getIndex()
		return index
	end

	function hand.getItem()
		return smartglasses.smartChestList()[index]
	end

	function hand.importItem(option)
		option = option or {}
		option.toSlot = index
		return smartglasses.smartChestImportItem(option)
	end

	function hand.exportItem(option)
		option = option or {}
		option.fromSlot = index
		return smartglasses.smartChestExportItem(option)
	end

	function hand.getPos()
		return smartglasses.smartHandPos(index)
	end

	function hand.setPos(x, y, z)
		local arg = type(x) == 'table' and x or { x = x, y = y, z = z }
		return smartglasses.smartHandMove(index, arg)
	end

	function hand.suck(...)
		return smartglasses.smartHandSuckItem(index, ...)
	end

	function hand.drop(...)
		return smartglasses.smartHandDropItem(index, ...)
	end

	function hand.attack(...)
		return smartglasses.smartHandAttack(index, ...)
	end

	function hand.dig(...)
		return smartglasses.smartHandDig(index, ...)
	end

	function hand.use(...)
		return smartglasses.smartHandUse(index, ...)
	end

	return hand
end

function _ENV.wrapSmartHand(index)
	return createHand(index)
end

---- END SMARTCHEST ----

for k, v in pairs(native) do
	_ENV[k] = v
end
