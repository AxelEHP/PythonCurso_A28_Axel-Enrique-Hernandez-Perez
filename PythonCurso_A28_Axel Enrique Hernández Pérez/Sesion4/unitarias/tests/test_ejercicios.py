"""Pruebas unitarias para Calculadora usando fixture y parametrización.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

import pytest

if __name__ == "__main__":
    sys.path.insert(0, str(Path(__file__).resolve().parents[3]))

from Sesion4.unitarias.src.ejercicios import Calculadora  # noqa: E402


@pytest.fixture
def calc() -> Calculadora:
    """Provee una instancia de Calculadora para las pruebas."""
    return Calculadora()


class TestCalculadora:
    """Suite completa de pruebas para Calculadora."""

    @pytest.mark.parametrize(
        "a, b, esperado",
        [
            (3, 5, 8),
            (-2, 7, 5),
            (0, 0, 0),
            (2.5, 1.5, 4.0),
        ],
    )
    def test_sumar(
        self,
        calc: Calculadora,
        a: float,
        b: float,
        esperado: float,
    ) -> None:
        """Verifica la suma con enteros, negativos, cero y decimales."""
        assert calc.sumar(a, b) == pytest.approx(esperado)

    @pytest.mark.parametrize(
        "a, b, esperado",
        [
            (10, 4, 6),
            (4, 10, -6),
            (-3, -7, 4),
            (5.5, 2.2, 3.3),
        ],
    )
    def test_restar(
        self,
        calc: Calculadora,
        a: float,
        b: float,
        esperado: float,
    ) -> None:
        """Verifica la resta con distintos valores."""
        assert calc.restar(a, b) == pytest.approx(esperado)

    @pytest.mark.parametrize(
        "a, b, esperado",
        [
            (6, 7, 42),
            (8, 0, 0),
            (-3, 4, -12),
            (2.5, 4, 10.0),
        ],
    )
    def test_multiplicar(
        self,
        calc: Calculadora,
        a: float,
        b: float,
        esperado: float,
    ) -> None:
        """Verifica la multiplicación con positivos, cero y negativos."""
        assert calc.multiplicar(a, b) == pytest.approx(esperado)

    @pytest.mark.parametrize(
        "a, b, esperado",
        [
            (20, 4, 5),
            (-15, 3, -5),
            (7, 2, 3.5),
            (0, 5, 0),
        ],
    )
    def test_dividir(
        self,
        calc: Calculadora,
        a: float,
        b: float,
        esperado: float,
    ) -> None:
        """Verifica la división válida."""
        assert calc.dividir(a, b) == pytest.approx(esperado)

    @pytest.mark.parametrize("dividendo", [10, 0, -5])
    def test_dividir_entre_cero(
        self,
        calc: Calculadora,
        dividendo: float,
    ) -> None:
        """Verifica que dividir entre cero lance ValueError."""
        with pytest.raises(ValueError, match="No se puede dividir entre cero"):
            calc.dividir(dividendo, 0)

    @pytest.mark.parametrize(
        "base, exponente, esperado",
        [
            (2, 5, 32),
            (9, 0, 1),
            (4, 0.5, 2.0),
            (-2, 3, -8),
        ],
    )
    def test_potencia(
        self,
        calc: Calculadora,
        base: float,
        exponente: float,
        esperado: float,
    ) -> None:
        """Verifica el cálculo de potencias."""
        assert calc.potencia(base, exponente) == pytest.approx(esperado)

    @pytest.mark.parametrize(
        "cantidad, pct, esperado",
        [
            (200, 16, 32.0),
            (150, 0, 0.0),
            (50, 50, 25.0),
        ],
    )
    def test_porcentaje(
        self,
        calc: Calculadora,
        cantidad: float,
        pct: float,
        esperado: float,
    ) -> None:
        """Verifica el cálculo de porcentajes válidos."""
        assert calc.porcentaje(cantidad, pct) == pytest.approx(esperado)

    @pytest.mark.parametrize("cantidad, pct", [(-10, 10), (100, -5)])
    def test_porcentaje_valores_negativos(
        self,
        calc: Calculadora,
        cantidad: float,
        pct: float,
    ) -> None:
        """Verifica que valores negativos en porcentaje lancen ValueError."""
        with pytest.raises(ValueError, match="no pueden ser negativos"):
            calc.porcentaje(cantidad, pct)


if __name__ == "__main__":
    raise SystemExit(pytest.main([__file__, "-v"]))
