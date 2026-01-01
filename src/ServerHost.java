import maths.*;

import java.io.*;

public class ServerHost
{
	public static void main(String[] args) throws IOException
	{
		Maths.ConstantProvider.ServerHost.host(new File("constants"), 80);
	}
}