"""Ejercicios de pruebas unitarias con Calculadora (Sesión 4).

Autor: Axel Hernandez
"""


class Calculadora:
    """Calculadora aritmética básica y porcentual para pruebas con pytest."""

    def sumar(self, a: float, b: float) -> float:
        """Retorna la suma de a y b."""
        return a + b

    def restar(self, a: float, b: float) -> float:
        """Retorna la resta de a menos b."""
        return a - b

    def multiplicar(self, a: float, b: float) -> float:
        """Retorna el producto de a por b."""
        return a * b

    def dividir(self, a: float, b: float) -> float:
        """Retorna la división de a entre b."""
        if b == 0:
            raise ValueError("No se puede dividir entre cero.")
        return a / b

    def potencia(self, base: float, exponente: float) -> float:
        """Retorna base elevada al exponente indicado."""
        return base**exponente

    def porcentaje(self, cantidad: float, porcentaje: float) -> float:
        """Calcula el porcentaje indicado de una cantidad no negativa."""
        if cantidad < 0 or porcentaje < 0:
            raise ValueError(
                "La cantidad y el porcentaje no pueden ser negativos."
            )
        return (cantidad * porcentaje) / 100


if __name__ == "__main__":
    calc = Calculadora()
    print("=== Calculadora (Autor: Axel Hernandez) ===")
    print(f"3 + 5 = {calc.sumar(3, 5)}")
    print(f"10 - 4 = {calc.restar(10, 4)}")
    print(f"6 * 7 = {calc.multiplicar(6, 7)}")
    print(f"20 / 4 = {calc.dividir(20, 4)}")
    print(f"2 ** 5 = {calc.potencia(2, 5)}")
    print(f"16% de 200 = {calc.porcentaje(200, 16)}")
