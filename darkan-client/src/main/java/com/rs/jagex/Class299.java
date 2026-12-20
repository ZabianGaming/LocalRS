package com.rs.jagex;

public class Class299 implements Interface27 {

	static LRUCache aClass229_3545 = new LRUCache(128, 4);

	public static void method5313(int i_0, int i_1, int i_2, int i_3, int i_4, int i_5, int i_6) {
		Node_Sub31 class282_sub31_8 = null;
		for (Node_Sub31 class282_sub31_9 = (Node_Sub31) Node_Sub31.aClass482_7775.head(); class282_sub31_9 != null; class282_sub31_9 = (Node_Sub31) Node_Sub31.aClass482_7775.next())
			if (i_0 == class282_sub31_9.anInt7764 && class282_sub31_9.anInt7762 == i_1 && i_2 == class282_sub31_9.anInt7763 && i_3 == class282_sub31_9.anInt7766) {
				class282_sub31_8 = class282_sub31_9;
				break;
			}
		if (class282_sub31_8 == null) {
			class282_sub31_8 = new Node_Sub31();
			class282_sub31_8.anInt7764 = i_0;
			class282_sub31_8.anInt7766 = i_3;
			class282_sub31_8.anInt7762 = i_1;
			class282_sub31_8.anInt7763 = i_2;
			if (i_1 >= 0 && i_2 >= 0 && i_1 < IndexLoaders.MAP_REGION_DECODER.getSizeX() && i_2 < IndexLoaders.MAP_REGION_DECODER.getSizeY())
				EntityNode_Sub4.method12585(class282_sub31_8);
			Node_Sub31.aClass482_7775.append(class282_sub31_8);
		}
		class282_sub31_8.anInt7769 = i_4;
		class282_sub31_8.anInt7771 = i_5;
		class282_sub31_8.anInt7772 = i_6;
		class282_sub31_8.aBool7773 = true;
		class282_sub31_8.aBool7774 = false;
	}

	public static void method5316(int i_0, int i_1, int i_2, int i_3, int i_4, int i_5, int i_6) {
		if (i_3 == i_2)
			Class532_Sub1.method12838(i_0, i_1, i_2, i_4, i_5, i_6);
		else if (i_0 - i_2 >= Class532.anInt7071 && i_0 + i_2 <= Class532.anInt7069 && i_1 - i_3 >= Class532.anInt7070 && i_3 + i_1 <= Class532.anInt7068)
			MaterialProp30.method15241(i_0, i_1, i_2, i_3, i_4, i_5, i_6);
		else
			ClanVarDefinitions.method6824(i_0, i_1, i_2, i_3, i_4, i_5, i_6);
	}

	Class393 aClass393_3541;

	int anInt3540;

	int anInt3544;

	Interface2[] anInterface2Array3539;

	AbstractRenderer aAbstractRenderer_3542;

	boolean aBool3546;

	Class299(Class393 class393_1, int i_2, int i_3, Class29 class29_4) {
		aClass393_3541 = class393_1;
		anInt3540 = i_2;
		anInt3544 = i_3;
		anInterface2Array3539 = new Interface2[aClass393_3541.anInterface3Array4782.length];
		for (int i_5 = 0; i_5 < anInterface2Array3539.length; i_5++)
			anInterface2Array3539[i_5] = class29_4.method781(aClass393_3541.anInterface3Array4782[i_5]);
	}

	@Override
	public void method157() {
	}

	@Override
	public void method158() {
		if (Renderers.CURRENT_RENDERER != aAbstractRenderer_3542) {
			aAbstractRenderer_3542 = Renderers.CURRENT_RENDERER;
			aBool3546 = true;
		}
		aAbstractRenderer_3542.ba(3, 0);
		Interface2[] arr_1 = anInterface2Array3539;
		for (Interface2 interface2_3 : arr_1) {
			if (interface2_3 != null)
				interface2_3.method22();
		}
	}

	@Override
	public void method159() {
		if (Renderers.CURRENT_RENDERER != aAbstractRenderer_3542) {
			aAbstractRenderer_3542 = Renderers.CURRENT_RENDERER;
			aBool3546 = true;
		}
		aAbstractRenderer_3542.ba(3, 0);
		Interface2[] arr_1 = anInterface2Array3539;
		for (Interface2 interface2_3 : arr_1) {
			if (interface2_3 != null)
				interface2_3.method22();
		}
	}

	@Override
	public void method161() {
		if (aAbstractRenderer_3542 != Renderers.CURRENT_RENDERER) {
			aAbstractRenderer_3542 = Renderers.CURRENT_RENDERER;
			aBool3546 = true;
		}
		aAbstractRenderer_3542.ba(3, 0);
		Interface2[] arr_2 = anInterface2Array3539;
		for (Interface2 interface2_4 : arr_2) {
			if (interface2_4 != null)
				interface2_4.method22();
		}
	}

	@Override
	public void method186() {
	}

	@Override
	public void method187() {
		boolean bool_11 = true;
		Interface2[] arr_3 = anInterface2Array3539;
		for (Interface2 interface2_5 : arr_3) {
			if (interface2_5 != null)
				interface2_5.method20(bool_11 || aBool3546);
		}
		aBool3546 = false;
	}

	@Override
	public void method188() {
	}

	@Override
	public boolean method189(long long_1) {
		return Utils.time() >= long_1 + anInt3540;
	}

	@Override
	public int method190() {
		return anInt3544;
	}

	@Override
	public int method191() {
		int i_2 = 0;
		Interface2[] arr_3 = anInterface2Array3539;
		for (Interface2 interface2_5 : arr_3) {
			if (interface2_5 == null || interface2_5.method10())
				++i_2;
		}
		return i_2 * 100 / anInterface2Array3539.length;
	}

	@Override
	public boolean method193(long long_1) {
		return Utils.time() >= long_1 + (anInt3540 * -239238277 * 2055594931);
	}

	@Override
	public void method195() {
		if (Renderers.CURRENT_RENDERER != aAbstractRenderer_3542) {
			aAbstractRenderer_3542 = Renderers.CURRENT_RENDERER;
			aBool3546 = true;
		}
		aAbstractRenderer_3542.ba(3, 0);
		Interface2[] arr_1 = anInterface2Array3539;
		for (Interface2 interface2_3 : arr_1) {
			if (interface2_3 != null)
				interface2_3.method22();
		}
	}

	@Override
	public int method196() {
		int i_1 = 0;
		Interface2[] arr_2 = anInterface2Array3539;
		for (Interface2 interface2_4 : arr_2) {
			if (interface2_4 == null || interface2_4.method10())
				++i_1;
		}
		return i_1 * 100 / anInterface2Array3539.length;
	}

	@Override
	public int method197() {
		int i_1 = 0;
		Interface2[] arr_2 = anInterface2Array3539;
		for (Interface2 interface2_4 : arr_2) {
			if (interface2_4 == null || interface2_4.method10())
				++i_1;
		}
		return i_1 * 100 / anInterface2Array3539.length;
	}

	@Override
	public int method198() {
		int i_1 = 0;
		Interface2[] arr_2 = anInterface2Array3539;
		for (Interface2 interface2_4 : arr_2) {
			if (interface2_4 == null || interface2_4.method10())
				++i_1;
		}
		return i_1 * 100 / anInterface2Array3539.length;
	}

	@Override
	public int method71() {
		return -1024317477 * anInt3544 * 1396538451;
	}

	@Override
	public int method72() {
		return -1024317477 * anInt3544 * 1396538451;
	}
}
