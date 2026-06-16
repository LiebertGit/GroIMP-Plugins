package de.grogra.categorizedExporter.dxf;


import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Stack;

import javax.vecmath.Matrix4d;

import de.grogra.categorizedExporter.TargetEdgeClusterOfNode;
import de.grogra.categorizedExporter.SceneTreeWithShaderAndCategory;
import de.grogra.graph.Graph;
import de.grogra.graph.impl.Edge;
import de.grogra.graph.impl.Node;
import de.grogra.imp3d.View3D;
import de.grogra.imp3d.io.SceneGraphExport;
import de.grogra.imp3d.objects.Attributes;
import de.grogra.imp3d.objects.SceneTree;
import de.grogra.imp3d.objects.SceneTree.InnerNode;
import de.grogra.imp3d.objects.SceneTree.Leaf;
//import de.grogra.imp3d.objects.SceneTree.Leaf;
//import de.grogra.imp3d.objects.SceneTreeWithShader;
import de.grogra.pf.io.*;
import de.grogra.util.MimeType;

public class DXFExport extends SceneGraphExport implements FileWriterSource
{
	public static final MetaDataKey<Float> FLATNESS = new MetaDataKey<Float> ("flatness");
	public TargetEdgeClusterOfNode cluster = new TargetEdgeClusterOfNode();

	//	public static final MimeType MIME_TYPE = new MimeType ("model/x-dxf", null);
	//	public static final IOFlavor FLAVOR = new IOFlavor (MIME_TYPE,
	//		IOFlavor.FILE_WRITER, null);

	PrintWriter out;
	
	//ArrayList<Integer> nodeIds = new ArrayList<Integer>();
	final Stack matrixStack = new Stack();
	
	public DXFExport (FilterItem item, FilterSource source)
	{
		super (item, source);
		//		setFlavor (FLAVOR);
		setFlavor (item.getOutputFlavor ());
		
		// put an initial identity transform into the matrixStack
		Matrix4d m = new Matrix4d();
		m.setIdentity();
		matrixStack.push(m);
	}

	@Override
	protected void beginGroup (InnerNode group) throws IOException
	{
		// TODO Auto-generated method stub
//		System.err.println ("begingroup was called");
		// push new transformation matrix onto matrix stack
		Matrix4d m = (Matrix4d)matrixStack.peek();
		Matrix4d n = new Matrix4d();
		group.transform(m, n);
		matrixStack.push(n);
	}

	@Override
	protected SceneTree createSceneTree (View3D scene)
	{
		// TODO Auto-generated method stub
//		System.err.println ("createSceneTree was called");
		//		return null;
		SceneTreeWithShaderAndCategory t = new SceneTreeWithShaderAndCategory(scene)
		{

			SceneTreeWithShaderAndCategory t;
			@Override
			protected boolean acceptLeaf (Object object, boolean asNode)
			{
				// TODO Auto-generated method stub
//				System.err.println ("acceptLeaf was called: " + asNode + ", "
//					+ object);
				return getExportFor(object, asNode) != null;
			}

			@Override
			protected CatLeaf createLeaf (Object object, boolean asNode, long id)
			{
				// TODO Auto-generated method stub
//				System.err.println ("createLeaf was called");
				CatLeaf l = new CatLeaf (object, asNode, id);
				init (l);
				return l;
			}
		};
		this.cluster.clearEdgeCluster();
		this.cluster.clearGeometricalId();
		t.createTree (true);
		return t;
	}

	@Override
	protected void endGroup (InnerNode group) throws IOException
	{
		// TODO Auto-generated method stub
//		System.err.println ("endgroup was called");
		// remove transformation matrix from matrix stack
		matrixStack.pop();
	}

	public void write (File file) throws IOException
	{
		// TODO Auto-generated method stub
//		System.err.println ("write was called: " + file);
		FileWriter fw = new FileWriter (file);
		BufferedWriter br = new BufferedWriter (fw);
		out = new PrintWriter(br);
		
		// write header
		out.println("0");
		out.println("SECTION");
		out.println("2");
		out.println("ENTITIES");
		// write contents of the graph (geometrical)
		write ();
		// write footer
		out.println("0");
		out.println("ENDSEC");
		
		//nongeometrical Section
		out.println("0");
		out.println("SECTION");
		out.println("2");
		out.println("OBJECTS");
		writeGroups();
		out.println("EOF");
		
		out.close ();
		br.close ();
		fw.close ();
	}

	public NodeExport getExportFor (Object object, boolean asNode)
	{
		if (object instanceof Node && ((Node)object).getIgnored()) {
			return null;
		}
		
		if(object instanceof Node) {
			this.cluster.initEdgeMap(object, Graph.REFINEMENT_EDGE);
		}		
		Object s = getGraphState ().getObjectDefault (object, asNode,
			Attributes.SHAPE, null);
		if (s == null)
		{
			return null;
		}
		NodeExport ex = super.getExportFor (s, asNode);
		if (ex != null)
		{
			return ex;
		}
		return null;
	}
	
	void writeGroups() {
		
		this.cluster.removeEmptyTargets();
		HashMap<Integer, List<Integer>> hmap = cluster.getTargetEdgeCluster();
		
		if(hmap.isEmpty()){
			return;
		}
		/**
		 * ROOT DICTIONARY
		 */
		out.println("0");
		out.println("DICTIONARY");
		out.println("5");
		//this value has to be unique
		out.println("DICT_ROOT");
		//subclass
		out.println("100");
		out.println("AcDbDictionary");
		//Duplicate record cloning flag (determines how to merge duplicate entries
		out.println("281");
		//Not applicable
		out.println("1");
		out.println("3");
		out.println("ACAD_GROUP");
		out.println("350");
		out.println("DICT_NODEGROUPS");
		
		/**
		 * GROUP DICTIONARY
		 */
		out.println("0");
		out.println("DICTIONARY");
		out.println("5");
		out.println("DICT_NODEGROUPS");	
		out.println("281");
		out.println("1");
		// create GROUPs for every AggregationNodeID
		for(Entry<Integer, List<Integer>> entry:  hmap.entrySet()) {
			
			out.println("3");
			//Label
			out.println("AggNode_"+entry.getKey());
			out.println("350");
			//Handle
			out.println("GROUP_"+entry.getKey());
		}

		/**
		 * GROUPs
		 */
		for(Entry<Integer, List<Integer>> entry:  hmap.entrySet()) {
			out.println("0");
			out.println("GROUP");
			out.println("5");
			out.println("GROUP_"+entry.getKey());
			//CAD-Tools often use reactor system
			//reactor for linking
			//
			// --- important --- 
			// if CAD Programs with DXF R14 and higher do still break
			// comment this part out "{ 102 .. 102 }"
			out.println("102");
			out.println("{");
			//declares a trace back reference to dictionary
			out.println("330");
			out.println("DICT_NODEGROUPS");
			out.println("102");
			out.println("}");
			//declares ownership by the stated
			out.println("330");
			out.println("DICT_NODEGROUPS");
			out.println("300");
			out.println("AggNode_"+entry.getKey());
			//Group flags
			out.println("70");
			// 0 = normal group
			out.println("0");
			
			List<Integer> catGeometricalIds = cluster.getCatGeometricalIds(entry.getKey());
			for(Integer id : catGeometricalIds) {
				out.println("340");
				out.println(id);
			}
			//commenteted this out, since most   CAD programs do not suppert official DXF specifications
			//and break
			//extendXDataGroup(geometricalIds, entry);
		}
	}

	private void extendXDataGroup (List<Integer> geometricalIds, Entry<Integer, List<Integer>> entry) {
		out.println("1001");
		out.println("REFINEMENT_EDGES");
		for(int id : entry.getValue()) {
			if(!geometricalIds.contains(id)) {
				out.println("1070");
				out.println(id);
			}
		}
	}
}

