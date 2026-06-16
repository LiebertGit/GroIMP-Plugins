module imp3d.selection {
	exports de.grogra.imp3d.advancedselection.selection;
	exports de.grogra.imp3d.advancedselection.aggregation;
	exports de.grogra.imp3d.advancedselection.dialogs;
	exports de.grogra.imp3d.advancedselection.objects;
	exports de.grogra.imp3d.advancedselection.selection.impl;
	exports de.grogra.imp3d.advancedselection.navigation;
	exports de.grogra.imp3d.advancedselection.spatialpartition;
	
	requires graph;
	requires imp;
	requires imp3d;
	requires platform;
	requires platform.core;
	requires platform.swing;
	requires utilities;
	requires xl.impl;
	requires rgg;
	requires math;
	requires vecmath;
	requires xl.core;
	
	requires java.desktop;
	
}