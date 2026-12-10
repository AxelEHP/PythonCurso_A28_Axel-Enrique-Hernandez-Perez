"""Pruebas unitarias para ejercicios_inyeccion.py (Sesión 4).

Autor: Axel Hernandez
"""

from pathlib import Path
import sys
from unittest.mock import MagicMock, call

from dependency_injector import providers
import pytest

if __name__ == "__main__":
    sys.path.insert(0, str(Path(__file__).resolve().parents[3]))

from Sesion4.unitarias.src.ejercicios_inyeccion import (  # noqa: E402
    Container,
    Logger,
    Repositorio,
    ServicioOrden,
)


@pytest.fixture
def logger_mock() -> MagicMock:
    """Provee un mock con la especificación de Logger."""
    return MagicMock(spec=Logger)


@pytest.fixture
def repo_mock() -> MagicMock:
    """Provee un mock con la especificación de Repositorio."""
    return MagicMock(spec=Repositorio)


@pytest.fixture
def servicio(logger_mock: MagicMock, repo_mock: MagicMock) -> ServicioOrden:
    """Provee un ServicioOrden con dependencias simuladas."""
    return ServicioOrden(logger=logger_mock, repo=repo_mock)


@pytest.fixture
def container() -> Container:
    """Provee un contenedor declarativo nuevo por prueba."""
    return Container()


# ---------------------------------------------------------------------------- #
# Logger
# ---------------------------------------------------------------------------- #
class TestLogger:
    """Pruebas unitarias para la clase Logger."""

    def test_info_imprime_mensaje_con_formato(self, capsys) -> None:
        """Verifica el formato estándar de salida de Logger.info."""
        Logger().info("hola")

        assert capsys.readouterr().out == "[INFO] -- hola\n"

    @pytest.mark.parametrize(
        "mensaje, esperado",
        [
            ("", "[INFO] -- \n"),
            ("Procesando orden...", "[INFO] -- Procesando orden...\n"),
            (123, "[INFO] -- 123\n"),
            (None, "[INFO] -- None\n"),
            (True, "[INFO] -- True\n"),
        ],
    )
    def test_info_formatea_distintos_valores(
        self,
        capsys,
        mensaje,
        esperado: str,
    ) -> None:
        """Verifica que Logger.info formatee distintos tipos de valores."""
        Logger().info(mensaje)

        assert capsys.readouterr().out == esperado


# ---------------------------------------------------------------------------- #
# Repositorio
# ---------------------------------------------------------------------------- #
class TestRepositorio:
    """Pruebas unitarias para la clase Repositorio."""

    def test_guardar_imprime_datos(self, capsys) -> None:
        """Verifica la salida estándar al guardar datos."""
        Repositorio().guardar("Guardando")

        assert capsys.readouterr().out == "Imprimiendo datos --- Guardando\n"

    @pytest.mark.parametrize(
        "data, esperado",
        [
            ({"id": 1}, "Imprimiendo datos --- {'id': 1}\n"),
            ([1, 2], "Imprimiendo datos --- [1, 2]\n"),
            (None, "Imprimiendo datos --- None\n"),
            ("", "Imprimiendo datos --- \n"),
            (123, "Imprimiendo datos --- 123\n"),
            (True, "Imprimiendo datos --- True\n"),
        ],
    )
    def test_guardar_formatea_distintos_valores(
        self,
        capsys,
        data,
        esperado: str,
    ) -> None:
        """Verifica que Repositorio.guardar formatee distintos tipos de datos."""
        Repositorio().guardar(data)

        assert capsys.readouterr().out == esperado


# ---------------------------------------------------------------------------- #
# ServicioOrden
# ---------------------------------------------------------------------------- #
class TestServicioOrden:
    """Pruebas unitarias para la clase ServicioOrden."""

    def test_inicializacion_asigna_dependencias(
        self,
        servicio: ServicioOrden,
        logger_mock: MagicMock,
        repo_mock: MagicMock,
    ) -> None:
        """Verifica que las dependencias queden asignadas en la instancia."""
        assert servicio.logger is logger_mock
        assert servicio.repo is repo_mock

    def test_procesar_llama_logger_y_repo(
        self,
        servicio: ServicioOrden,
        logger_mock: MagicMock,
        repo_mock: MagicMock,
    ) -> None:
        """Verifica las llamadas exactas a Logger.info y Repositorio.guardar."""
        servicio.procesar()

        logger_mock.info.assert_called_once_with("Procesando orden...")
        repo_mock.guardar.assert_called_once_with("Guardando")

    def test_procesar_respeta_orden_de_llamadas(self) -> None:
        """Verifica que primero registre el log y después guarde en el repo."""
        orquestador = MagicMock()
        orquestador.attach_mock(MagicMock(spec=Logger), "logger")
        orquestador.attach_mock(MagicMock(spec=Repositorio), "repo")

        servicio_orden = ServicioOrden(
            logger=orquestador.logger,
            repo=orquestador.repo,
        )
        servicio_orden.procesar()

        assert orquestador.mock_calls == [
            call.logger.info("Procesando orden..."),
            call.repo.guardar("Guardando"),
        ]

    def test_procesar_con_dependencias_reales(self, capsys) -> None:
        """Verifica la ejecución integrada con Logger y Repositorio reales."""
        servicio_real = ServicioOrden(logger=Logger(), repo=Repositorio())
        servicio_real.procesar()

        assert capsys.readouterr().out == (
            "[INFO] -- Procesando orden...\n"
            "Imprimiendo datos --- Guardando\n"
        )

    def test_procesar_propaga_error_de_repositorio(
        self,
        servicio: ServicioOrden,
        logger_mock: MagicMock,
        repo_mock: MagicMock,
    ) -> None:
        """Verifica que si repo.guardar falla, la excepción se propague."""
        repo_mock.guardar.side_effect = RuntimeError("Error al persistir")

        with pytest.raises(RuntimeError, match="Error al persistir"):
            servicio.procesar()

        logger_mock.info.assert_called_once_with("Procesando orden...")


# ---------------------------------------------------------------------------- #
# Container
# ---------------------------------------------------------------------------- #
class TestContainer:
    """Pruebas unitarias y de integración para el contenedor DI."""

    def test_logger_es_singleton(self, container: Container) -> None:
        """Verifica que el proveedor logger devuelva siempre la misma instancia."""
        logger_1 = container.logger()
        logger_2 = container.logger()

        assert isinstance(logger_1, Logger)
        assert logger_1 is logger_2

    def test_repo_es_factory(self, container: Container) -> None:
        """Verifica que el proveedor repo cree una instancia nueva cada vez."""
        repo_1 = container.repo()
        repo_2 = container.repo()

        assert isinstance(repo_1, Repositorio)
        assert isinstance(repo_2, Repositorio)
        assert repo_1 is not repo_2

    def test_service_orden_resuelve_dependencias(
        self,
        container: Container,
    ) -> None:
        """Verifica que service_orden inyecte Logger singleton y Repo factory."""
        orden_1 = container.service_orden()
        orden_2 = container.service_orden()

        assert isinstance(orden_1, ServicioOrden)
        assert isinstance(orden_2, ServicioOrden)
        assert orden_1 is not orden_2
        assert orden_1.logger is orden_2.logger
        assert orden_1.logger is container.logger()
        assert isinstance(orden_1.repo, Repositorio)
        assert orden_1.repo is not orden_2.repo

    def test_service_orden_procesar_integracion(
        self,
        container: Container,
        capsys,
    ) -> None:
        """Verifica el flujo completo resuelto desde el contenedor."""
        container.service_orden().procesar()

        assert capsys.readouterr().out == (
            "[INFO] -- Procesando orden...\n"
            "Imprimiendo datos --- Guardando\n"
        )

    def test_override_dependencias(
        self,
        container: Container,
        logger_mock: MagicMock,
        repo_mock: MagicMock,
    ) -> None:
        """Verifica que override sustituya dependencias y luego las restaure."""
        with (
            container.logger.override(providers.Object(logger_mock)),
            container.repo.override(providers.Object(repo_mock)),
        ):
            orden = container.service_orden()
            orden.procesar()

        logger_mock.info.assert_called_once_with("Procesando orden...")
        repo_mock.guardar.assert_called_once_with("Guardando")

        orden_restaurada = container.service_orden()
        assert isinstance(orden_restaurada.logger, Logger)
        assert isinstance(orden_restaurada.repo, Repositorio)


if __name__ == "__main__":
    raise SystemExit(pytest.main([__file__, "-v"]))
