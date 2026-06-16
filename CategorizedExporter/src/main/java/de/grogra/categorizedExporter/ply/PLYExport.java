/*
  * Copyright (C) 2021 GroIMP Developer Team
  *
  * This program is free software; you can redistribute it and/or
  * modify it under the terms of the GNU General Public License
  * as published by the Free Software Foundation; either version 3
  * of the License, or any later version.
  *
  * This program is distributed in the hope that it will be useful,
  * but WITHOUT ANY WARRANTY; without even the implied warranty of
  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
  * GNU General Public License for more details.
  *
  * You should have received a copy of the GNU General Public License
  * along with this program; if not, write to the Free Software
  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 
02111-1307, USA.
  */

package de.grogra.categorizedExporter.ply;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Stack;

import javax.vecmath.Matrix4d;

import de.grogra.imp3d.io.SceneGraphExport;
import de.grogra.imp3d.objects.Attributes;
import de.grogra.imp3d.objects.SceneTree;
import de.grogra.imp3d.objects.SceneTreeWithShader;
import de.grogra.imp3d.objects.SceneTree.InnerNode;
import de.grogra.categorizedExporter.SceneTreeWithShaderAndCategory;
import de.grogra.graph.impl.Node;
import de.grogra.imp3d.View3D;
import de.grogra.pf.io.FileWriterSource;
import de.grogra.pf.io.FilterItem;
import de.grogra.pf.io.FilterSource;
import de.grogra.pf.ui.Workbench;


/**
 * A simple exporter for ASCII-PLY (Polygon File Format or Stanford Triangle Format) files.
 * 
 * http://en.wikipedia.org/wiki/PLY_(file_format)
 * 
 * MH 2020-01-18
 */

public class PLYExport extends SceneGraphExport implements FileWriterSource {

	public static final MetaDataKey<Float> FLATNESS = new MetaDataKey<Float> ("flatness");

	private Workbench workbench = null;

	protected StringBuffer outV = new StringBuffer();
	protected StringBuffer outF = new StringBuffer();

	final Stack<Matrix4d> matrixStack = new Stack<Matrix4d>();

	protected int primitives = 0;
	protected int vertices = 0;
	protected int facets = 0;

	public PLYExport(FilterItem item, FilterSource source) {
		super(item, source);
		setFlavor(item.getOutputFlavor()); // IOflavor retrieved from filter item each time
		
		// put an initial identity transform into the matrixStack
		Matrix4d m = new Matrix4d();
		m.setIdentity();
		matrixStack.push(m);
		
		workbench = Workbench.current();
	}


	@Override
	protected void beginGroup (InnerNode group) throws IOException {
		// push new transformation matrix onto matrix stack
		Matrix4d m = matrixStack.peek();
		Matrix4d n = new Matrix4d();
		group.transform(m, n);
		matrixStack.push(n);
	}

	@Override
	protected SceneTree createSceneTree (View3D scene) {
		SceneTree t = new SceneTreeWithShaderAndCategory (scene) {

			@Override
			protected boolean acceptLeaf(Object object, boolean asNode) {
				return getExportFor(object, asNode) != null;
			}

			@Override
			protected CatLeaf createLeaf(Object object, boolean asNode, long id) {
				CatLeaf l = new CatLeaf (object, asNode, id);
				init(l);
				return l;
			}
		};
		t.createTree(true, ( (Boolean) workbench.getProperty(Workbench.EXPORT_VISIBLE_LAYER) == null)? false: 
			(Boolean) workbench.getProperty(Workbench.EXPORT_VISIBLE_LAYER));
		return t;
	}

	@Override
	protected void endGroup (InnerNode group) throws IOException {
		// remove transformation matrix from matrix stack
		matrixStack.pop();
	}

	@Override
	public void write (File file) throws IOException {
		workbench.beginStatus(this);
		workbench.setStatus(this, "Export PLY", -1);

		//collect data from the graph
		write ();

		FileWriter fw = new FileWriter (file);
		BufferedWriter br = new BufferedWriter (fw);
		PrintWriter out = new PrintWriter(br);
		
		// write header
		out.println("ply");
		out.println("format ascii 1.0");
		out.println("comment Exported by GroIMP");
		out.println("element vertex "+vertices);
		out.println("property float x");
		out.println("property float y");
		out.println("property float z");
		out.println("property uchar red");
		out.println("property uchar green");
		out.println("property uchar blue");
		out.println("property float alpha");
		out.println("property uchar objectId");
		out.println("property list uchar int catIds");
		out.println("element face "+facets);
		out.println("property list uchar int vertex_indices");
		out.println("end_header");
		out.print(outV.toString());
		out.println(outF.toString());
		out.close ();
		br.close ();
		fw.close ();
		
		workbench.clearStatusAndProgress(this);
	}

	@SuppressWarnings("unchecked")
	@Override
	public NodeExport getExportFor (Object object, boolean asNode)
	{
		if (object instanceof Node && ((Node)object).getIgnored()) {
			return null;
		}
		Object s = getGraphState().getObjectDefault(object, asNode, Attributes.SHAPE, null);
		if (s == null) return null;
		NodeExport ex = super.getExportFor (s, asNode);
		if (ex != null) return ex;
		return null;
	}
	

	public void increaseProgress() {
		workbench.setIndeterminateProgress(this);
	}

}