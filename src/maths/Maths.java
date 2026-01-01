package maths;

import com.sun.net.httpserver.*;
import org.jetbrains.annotations.*;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;

public class Maths
{
	public static class NumberValue
	{
		public final NumberType type;
		private Number value;
		
		private NumberValue(@NotNull NumberType type)
		{
			this.type = type;
		}
		
		public void set(@NotNull String value)
		{
			this.value = type.parser.parse(value);
		}
		
		public void set(@NotNull NumberValue value)
		{
			set(value.toString());
		}
		
		public String toString()
		{
			return value.toString();
		}
		
		public NumberValue copy()
		{
			return NumberValue.Initialize(type, toString());
		}
		
		public static NumberValue Initialize(@NotNull NumberType type, @NotNull String value)
		{
			NumberValue numberValue = new NumberValue(type);
			numberValue.set(value);
			return numberValue;
		}
		
		public static class NumberType<Type extends Number>
		{
			public static final NumberType<java.lang.Byte> Byte = new NumberType<>("Byte", java.lang.Byte::parseByte);
			public static final NumberType<java.lang.Short> Short = new NumberType<>("Short", java.lang.Short::parseShort);
			public static final NumberType<java.lang.Integer> Integer = new NumberType<>("Integer", java.lang.Integer::parseInt);
			public static final NumberType<java.lang.Long> Long = new NumberType<>("Long", java.lang.Long::parseLong);
			public static final NumberType<java.lang.Float> Float = new NumberType<>("Float", java.lang.Float::parseFloat);
			public static final NumberType<java.lang.Double> Double = new NumberType<>("Double", java.lang.Double::parseDouble);
			
			public final String name;
			private final Parser parser;
			
			private NumberType(@NotNull String name, @NotNull Parser<Type> parser)
			{
				this.name = name;
				this.parser = parser;
			}
			
			public boolean is(NumberType<?> type)
			{
				return this.equals(type);
			}
			
			private interface Parser<Type extends Number>
			{
				Type parse(@NotNull String value);
			}
			
			public String toString()
			{
				return name;
			}
		}
	}
	
	public static class ArithmeticOperation
	{
		public final OperationType type;
		private NumberValue a = NumberValue.Initialize(NumberValue.NumberType.Byte, "0");
		private NumberValue b = NumberValue.Initialize(NumberValue.NumberType.Byte, "0");
		
		public static ArithmeticOperation construct(@NotNull OperationType type)
		{
			return new ArithmeticOperation(type);
		}
		
		private ArithmeticOperation(@NotNull OperationType type)
		{
			this.type = type;
		}
		
		public void setA(@NotNull NumberValue a)
		{
			this.a = a.copy();
		}
		
		public void setB(@NotNull NumberValue b)
		{
			this.b = b.copy();
		}
		
		public ArithmeticResult execute()
		{
			try
			{
				String result = type.operator.operate(a, b);
				return new ArithmeticResult(type, a.copy(), b.copy(), result);
			}
			catch (Exception error)
			{
				return new ArithmeticResult(type, a.copy(), b.copy(), error);
			}
		}
		
		public static class ArithmeticResult
		{
			private final Exception error;
			private final OperationType operation;
			private final NumberValue a;
			private final NumberValue b;
			private final String result;
			
			private ArithmeticResult(@NotNull OperationType operation, @NotNull NumberValue a, @NotNull NumberValue b, @NotNull String result)
			{
				this.operation = operation;
				this.a = a;
				this.b = b;
				this.result = result;
				error = null;
			}
			
			private ArithmeticResult(@NotNull OperationType operation, @NotNull NumberValue a, @NotNull NumberValue b, @NotNull Exception error)
			{
				this.operation = operation;
				this.a = a;
				this.b = b;
				this.error = error;
				result = null;
			}
			
			public NumberValue a()
			{
				return a.copy();
			}
			
			public NumberValue b()
			{
				return b.copy();
			}
			
			public OperationType operation()
			{
				return operation;
			}
			
			public boolean wasSuccessful()
			{
				return error == null;
			}
			
			public Exception getError()
			{
				if (wasSuccessful())
					throw new IllegalStateException("There was no error");
				else
					return error;
			}
			
			public NumberValue getResultAs(@NotNull NumberValue.NumberType type)
			{
				if (wasSuccessful())
					return NumberValue.Initialize(type, result);
				else
					throw new IllegalStateException("There was an error");
			}
		}
		
		public static class OperationType
		{
			public static final OperationType Multiply = new OperationType("Multiply", new MultiplicationOperator());
			public static final OperationType Divide = new OperationType("Divide", new DivisionOperator());
			public static final OperationType Add = new OperationType("Add", new AdditionOperator());
			public static final OperationType Subtract = new OperationType("Subtract", new SubtractionOperator());
			
			public final String name;
			private final Operator operator;
			
			private OperationType(@NotNull String name, @NotNull Operator operator)
			{
				this.name = name;
				this.operator = operator;
			}
			
			public static class UnsupportedType extends Exception
			{
				public final OperationType operation;
				public final NumberValue.NumberType unsupportedType;
				
				public UnsupportedType(@NotNull OperationType operation, @NotNull NumberValue.NumberType unsupportedType)
				{
					super(unsupportedType.name + " is not supported in " + operation + " operations.");
					this.operation = operation;
					this.unsupportedType = unsupportedType;
				}
			}
			
			private interface Operator
			{
				String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType;
			}
			
			private static class MultiplicationOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class DivisionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class AdditionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class SubtractionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
		}
	}
	
	public static class ConstantProvider
	{
		private static ServerConnection connection;
		
		public static void connectToServer(@NotNull String address)
		{
			if (connection != null)
				connection.close();
			connection = ServerConnection.create(address);
		}
		
		public static NumberValue getConstantAs(@NotNull String name, @NotNull NumberValue.NumberType type) throws UnsupportedType, ValueNotFound, NotConnected
		{
			ConstantDefinition definition = getConstant(name);
			if (definition.supports(type))
				return NumberValue.Initialize(type, definition.getLatestVersion().definition);
			else
				throw new UnsupportedType(definition.name, type);
		}
		
		private static ConstantDefinition getConstant(@NotNull String name) throws ValueNotFound, NotConnected
		{
			if (connection == null || !connection.isAlive())
				throw new NotConnected();
			
			String data = connection.get(name);
			if (data == null)
				throw new ValueNotFound(name);
			
			ConstantParser parser = new ConstantParser();
			parser.load(data);
			parser.parse();
			
			ArrayList<String> typeList = parser.getSupportedTypes();
			HashSet<String> typeSet = new HashSet<>(typeList);
			ArrayList<ConstantDefinition.Version> versions = new ArrayList<>();
			ArrayList<ArrayList<String>> versionData = parser.getVersions();
			for (ArrayList<String> version : versionData)
				versions.add(ConstantParser.parseVersion(version));
			
			return new ConstantDefinition(name, typeSet, versions);
		}
		
		public static class NotConnected extends Exception
		{
			public NotConnected()
			{
				super("ConstantProvider is not connected to a server.");
			}
		}
		
		public static class ValueNotFound extends Exception
		{
			public final String name;
			
			public ValueNotFound(@NotNull String name)
			{
				super("A constant value named " + name + " could not be found.");
				this.name = name;
			}
		}
		
		public static class UnsupportedType extends Exception
		{
			public final String constant;
			public final NumberValue.NumberType type;
			
			public UnsupportedType(@NotNull String constant, @NotNull NumberValue.NumberType type)
			{
				super(constant + " can not be provided as a " + type);
				this.constant = constant;
				this.type = type;
			}
		}
		
		private record ConstantDefinition(String name, Set<String> supportedTypes, List<Version> versions)
		{
			private Version getLatestVersion()
			{
				Version latestFoundVersion = null;
				for (Version version : versions)
					if (latestFoundVersion == null || latestFoundVersion.publicationTime < version.publicationTime)
						latestFoundVersion = version;
				return latestFoundVersion;
			}
			
			private boolean supports(@NotNull NumberValue.NumberType type)
			{
				return supportedTypes.contains(type.name);
			}
			
			private record Version(long publicationTime, String author, String approvedBy, String definition)
			{
			}
		}
		
		private static class ConstantParser
		{
			private String data;
			private ArrayList<ArrayList<String>> lines;
			
			private void load(@NotNull String data)
			{
				this.data = data;
				lines = null;
			}
			
			private void parse()
			{
				if (data == null)
					throw new IllegalStateException("No data has been loaded");
				
				StringBuilder builder = new StringBuilder();
				ArrayList<String> line = new ArrayList<>();
				lines = new ArrayList<>();
				for (int index = 0; index < data.length(); index++)
				{
					char ch = data.charAt(index);
					if (ch == ',' || ch == '\n')
					{
						line.add(builder.toString());
						builder = new StringBuilder();
					}
					if (ch == '\n')
					{
						lines.add(line);
						line = new ArrayList<>();
					}
					if (ch != ',' && ch != '\n')
						builder.append(ch);
				}
				line.add(builder.toString());
				lines.add(line);
			}
			
			private ArrayList<String> getSupportedTypes()
			{
				if (lines == null)
					throw new IllegalStateException("Data has not been parsed");
				return lines.getFirst();
			}
			
			private ArrayList<ArrayList<String>> getVersions()
			{
				if (lines == null)
					throw new IllegalStateException("Data has not been parsed");
				ArrayList<ArrayList<String>> versions = new ArrayList<>();
				for (int index = 1; index < lines.size(); index++)
					versions.add(lines.get(index));
				return versions;
			}
			
			private static ConstantDefinition.Version parseVersion(@NotNull ArrayList<String> data)
			{
				return new ConstantDefinition.Version(Long.parseLong(data.getFirst()), data.get(1), data.get(2), data.get(3));
			}
		}
		
		private record ServerConnection(HttpClient client, String address)
		{
			private static ServerConnection create(@NotNull String address)
			{
				return new ServerConnection(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(), address);
			}
			
			private ServerConnection(@NotNull HttpClient client, @NotNull String address)
			{
				this.client = client;
				this.address = address;
			}
			
			private boolean isAlive()
			{
				return !client.isTerminated();
			}
			
			private String get(@NotNull String request)
			{
				try
				{
					HttpResponse<String> response = client.send(HttpRequest.newBuilder().GET().uri(URI.create(address + "/" + request)).build(), HttpResponse.BodyHandlers.ofString());
					if (response == null || response.statusCode() == 404)
						return null;
					return response.body();
				}
				catch (IOException | InterruptedException e)
				{
					return null;
				}
			}
			
			private void close()
			{
				client.close();
			}
		}
		
		public static class ServerHost
		{
			public static void host(@NotNull File storageDirectory, int port) throws IOException
			{
				HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
				server.createContext("/", new Handler(storageDirectory));
				server.start();
				System.out.println("Server has started");
			}
			
			private record Handler(File storageDirectory) implements HttpHandler
			{
				private Handler(@NotNull File storageDirectory)
				{
					this.storageDirectory = storageDirectory;
				}
				
				@Override
				public void handle(HttpExchange exchange) throws IOException
				{
					try
					{
						String path = exchange.getRequestURI().getRawPath();
						File resource = new File(storageDirectory.getPath() + path);
						ContentStream content = null;
						if (resource.exists() && resource.canRead() && resource.isFile())
							content = new ContentStream(new BufferedInputStream(new FileInputStream(resource)), (int)resource.length());
						if (content == null)
						{
							System.out.println(exchange.getRemoteAddress() + " has requested " + path + " but it does not exist.");
							exchange.sendResponseHeaders(404, 0);
							exchange.getResponseBody().close();
						}
						else
						{
							System.out.println(exchange.getRemoteAddress() + " has requested " + path);
							exchange.sendResponseHeaders(200, content.size);
							StreamThread thread = new StreamThread(content.stream, new BufferedOutputStream(exchange.getResponseBody()));
							if (content.size > 50000000)
								thread.start();
							else
								thread.run();
						}
					}
					catch (Exception e)
					{
						e.printStackTrace();
						throw e;
					}
				}
			}
			
			static class StreamThread extends Thread
			{
				BufferedOutputStream out;
				BufferedInputStream in;
				
				StreamThread(BufferedInputStream in, BufferedOutputStream out)
				{
					this.in = in;
					this.out = out;
				}
				
				@Override
				public void run()
				{
					try
					{
						int data = in.read();
						while (data != -1)
						{
							out.write(data);
							data = in.read();
						}
					}
					catch (IOException e)
					{
						throw new RuntimeException(e);
					}
					try
					{
						out.close();
						in.close();
					}
					catch (IOException e)
					{
						throw new RuntimeException(e);
					}
				}
			}
			
			static class ContentStream
			{
				BufferedInputStream stream;
				int size;
				
				ContentStream(BufferedInputStream stream, int size)
				{
					this.stream = stream;
					this.size = size;
				}
			}
		}
	}
}