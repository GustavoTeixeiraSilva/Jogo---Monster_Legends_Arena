
import java.util.Arrays;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;

abstract class Monstro {
    private final String nome;
    private int vida;
    private final int vidaMaxima;
    private final int ataque;
    private final int defesa;
    private double multiplicadorDefesa;

    public Monstro(String nome, int vida, int ataque, int defesa) {
        this.nome = nome;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.ataque = ataque;
        this.defesa = defesa;
        this.multiplicadorDefesa = 1.0;
    }

    public String getNome() {
        return nome;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public int getAtaque() {
        return ataque;
    }

    public boolean isVivo() {
        return vida > 0;
    }

    @Override
    public String toString() {
        return nome + " (" + getTipo() + ") - " + vida + " HP";
    }

    public void receberDano(int danoBase) {
        int defesaEfetiva = (int) (defesa * multiplicadorDefesa);
        int danoFinal = Math.max(0, danoBase - defesaEfetiva);
        vida = Math.max(0, vida - danoFinal);

    }

    public void defenderIndividualmente() {
        multiplicadorDefesa = 2.0;
    }

    public void defenderEmGrupo() {
        multiplicadorDefesa = 1.5;
    }

    public void resetarDefesa() {
        multiplicadorDefesa = 1.0;
    }

    public abstract String getTipo();
}

class MonstroFogo extends Monstro {
    public MonstroFogo(String nome) {
        super(nome, 100, 35, 5);
    }

    @Override
    public int getAtaque() {
        return super.getAtaque() + 5;
    }

    @Override
    public String getTipo() {
        return "Fogo";
    }
}

class MonstroAgua extends Monstro {
    public MonstroAgua(String nome) {
        super(nome, 120, 20, 15);
    }

    @Override
    public String getTipo() {
        return "Água";
    }
}

class MonstroTerra extends Monstro {
    public MonstroTerra(String nome) {
        super(nome, 150, 15, 20);
    }

    @Override
    public void receberDano(int danoBase) {
        super.receberDano(Math.max(0, danoBase - 2));
    }

    @Override
    public String getTipo() {
        return "Terra";
    }
}

class Jogador {
    private final String nome;
    private final Monstro[] equipe;

    public Jogador(String nome, Monstro primeiro, Monstro segundo) {
        this.nome = nome;
        this.equipe = new Monstro[]{primeiro, segundo};
    }

    public String getNome() {
        return nome;
    }

    public Monstro getMonstro(int indice) {
        if (indice < 0 || indice >= equipe.length) {
            throw new IllegalArgumentException("Índice inválido.");
        }
        return equipe[indice];
    }

    public int getQuantidadeMonstros() {
        return equipe.length;
    }

    public boolean temMonstroVivo() {
        return Arrays.stream(equipe).anyMatch(Monstro::isVivo);
    }

    public void exibirStatus() {
        System.out.println("\nEquipe de " + nome);

        for (int i = 0; i < equipe.length; i++) {
            Monstro monstro = equipe[i];

            System.out.printf(
                    "[%d] %-12s | Tipo: %-6s | HP: %3d%s%n",
                    i,
                    monstro.getNome(),
                    monstro.getTipo(),
                    monstro.getVida(),
                    monstro.isVivo() ? "" : " | ELIMINADO"
            );
        }
    }

    public void defenderEmGrupo() {
        for (Monstro monstro : equipe) {
            if (monstro.isVivo()) {
                monstro.defenderEmGrupo();
            }
        }
    }

    public void resetarDefesas() {
        for (Monstro monstro : equipe) {
            monstro.resetarDefesa();
        }
    }
}

public class JogoMonsterLegends {
    private Jogador jogador1;
    private Jogador jogador2;
    private int turno;
    private int monstroSelecionado;
    private JFrame frame;
    private JPanel arena;
    private JLabel turnoLabel;
    private JLabel statusLabel;
    private JTextArea registro;
    private JButton atacarButton;
    private JButton ataqueGrupoButton;
    private JButton defenderButton;
    private JButton defenderEquipeButton;
    private JButton reiniciarButton;

    public JogoMonsterLegends() {
        novoJogo();
    }

    private void novoJogo() {
        jogador1 = new Jogador(
                "Jogador 1",
                new MonstroFogo("Firesaur"),
                new MonstroTerra("Rockilla")
        );

        jogador2 = new Jogador(
                "Jogador 2",
                new MonstroAgua("Mersnake"),
                new MonstroFogo("Vapwhirl")
        );

        turno = 1;
        monstroSelecionado = 0;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JogoMonsterLegends().iniciar());
    }

    public void iniciar() {
        configurarVisual();
        criarInterface();
    }

    private void configurarVisual() {
        UIManager.put("OptionPane.background", new Color(25, 30, 45));
        UIManager.put("Panel.background", new Color(25, 30, 45));
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
    }

    private void criarInterface() {
        frame = new JFrame("Monster Legends Arena");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(950, 680));
        frame.setSize(1120, 780);
        frame.setLocationRelativeTo(null);

        JPanel fundo = new JPanel(new BorderLayout(22, 18));
        fundo.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        fundo.setBackground(new Color(15, 18, 30));

        fundo.add(criarCabecalho(), BorderLayout.NORTH);

        arena = new JPanel(new GridLayout(1, 3, 18, 0));
        arena.setOpaque(false);
        fundo.add(arena, BorderLayout.CENTER);

        fundo.add(criarPainelInferior(), BorderLayout.SOUTH);
        frame.setContentPane(fundo);
        atualizarInterface();
        frame.setVisible(true);
    }

    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("MONSTER LEGENDS");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("ARENA  •  BATALHA POR TURNOS");
        subtitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        subtitulo.setForeground(new Color(143, 153, 180));
        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(3));
        titulos.add(subtitulo);

        JPanel infoTurno = new JPanel();
        infoTurno.setOpaque(false);
        infoTurno.setLayout(new BoxLayout(infoTurno, BoxLayout.Y_AXIS));
        turnoLabel = new JLabel();
        turnoLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        turnoLabel.setForeground(new Color(255, 190, 75));
        turnoLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(173, 183, 206));
        statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        infoTurno.add(turnoLabel);
        infoTurno.add(Box.createVerticalStrut(5));
        infoTurno.add(statusLabel);

        painel.add(titulos, BorderLayout.WEST);
        painel.add(infoTurno, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarPainelInferior() {
        JPanel inferior = new JPanel(new BorderLayout(18, 0));
        inferior.setOpaque(false);

        JPanel acoes = new JPanel(new BorderLayout(0, 10));
        acoes.setOpaque(false);
        JLabel tituloAcoes = new JLabel("ESCOLHA SUA JOGADA");
        tituloAcoes.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tituloAcoes.setForeground(new Color(143, 153, 180));

        JPanel gradeAcoes = new JPanel(new GridLayout(2, 2, 10, 10));
        gradeAcoes.setOpaque(false);
        atacarButton = criarBotao("⚔  Ataque individual", new Color(229, 111, 63));
        ataqueGrupoButton = criarBotao("✹  Ataque em grupo", new Color(179, 78, 89));
        defenderButton = criarBotao("⬟  Defesa individual", new Color(64, 117, 177));
        defenderEquipeButton = criarBotao("◈  Defesa em grupo", new Color(83, 91, 166));
        atacarButton.addActionListener(e -> atacarIndividualmente());
        ataqueGrupoButton.addActionListener(e -> atacarEmGrupo());
        defenderButton.addActionListener(e -> defenderIndividualmente());
        defenderEquipeButton.addActionListener(e -> defenderEquipe());
        gradeAcoes.add(atacarButton);
        gradeAcoes.add(ataqueGrupoButton);
        gradeAcoes.add(defenderButton);
        gradeAcoes.add(defenderEquipeButton);
        acoes.add(tituloAcoes, BorderLayout.NORTH);
        acoes.add(gradeAcoes, BorderLayout.CENTER);

        JPanel painelRegistro = new JPanel(new BorderLayout(0, 8));
        painelRegistro.setOpaque(false);
        JLabel tituloRegistro = new JLabel("REGISTRO DA ARENA");
        tituloRegistro.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tituloRegistro.setForeground(new Color(143, 153, 180));
        registro = new JTextArea(5, 28);
        registro.setEditable(false);
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);
        registro.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registro.setForeground(new Color(214, 221, 238));
        registro.setBackground(new Color(25, 30, 45));
        registro.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane rolagem = new JScrollPane(registro);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(48, 56, 76)));
        rolagem.getViewport().setBackground(new Color(25, 30, 45));
        painelRegistro.add(tituloRegistro, BorderLayout.NORTH);
        painelRegistro.add(rolagem, BorderLayout.CENTER);

        reiniciarButton = criarBotao("↻  NOVA PARTIDA", new Color(70, 78, 103));
        reiniciarButton.addActionListener(e -> reiniciarJogo());

        JPanel colunaAcoes = new JPanel(new BorderLayout(0, 10));
        colunaAcoes.setOpaque(false);
        colunaAcoes.add(acoes, BorderLayout.CENTER);
        colunaAcoes.add(reiniciarButton, BorderLayout.SOUTH);

        inferior.add(colunaAcoes, BorderLayout.CENTER);
        inferior.add(painelRegistro, BorderLayout.EAST);
        painelRegistro.setPreferredSize(new Dimension(340, 180));
        return inferior;
    }

    private JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setForeground(Color.WHITE);
        botao.setBackground(cor);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        botao.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    private void atualizarInterface() {
        Jogador atacante = obterAtacante();
        Jogador defensor = obterDefensor();
        garantirMonstroSelecionado(atacante);

        turnoLabel.setText("TURNO " + turno);
        statusLabel.setText("Vez de " + atacante.getNome());
        arena.removeAll();
        arena.add(criarPainelEquipe(atacante, true));

        JLabel vs = new JLabel("VS", SwingConstants.CENTER);
        vs.setFont(new Font("Segoe UI", Font.BOLD, 24));
        vs.setForeground(new Color(255, 190, 75));
        arena.add(vs);
        arena.add(criarPainelEquipe(defensor, false));
        arena.revalidate();
        arena.repaint();

        boolean jogoAtivo = jogador1.temMonstroVivo() && jogador2.temMonstroVivo();
        atacarButton.setEnabled(jogoAtivo);
        ataqueGrupoButton.setEnabled(jogoAtivo);
        defenderButton.setEnabled(jogoAtivo);
        defenderEquipeButton.setEnabled(jogoAtivo);
    }

    private JPanel criarPainelEquipe(Jogador jogador, boolean equipeAtiva) {
        JPanel equipe = new JPanel();
        equipe.setOpaque(false);
        equipe.setLayout(new BoxLayout(equipe, BoxLayout.Y_AXIS));

        JLabel nomeEquipe = new JLabel(jogador.getNome().toUpperCase());
        nomeEquipe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nomeEquipe.setForeground(equipeAtiva
                ? new Color(255, 190, 75) : new Color(143, 153, 180));
        nomeEquipe.setAlignmentX(Component.LEFT_ALIGNMENT);
        equipe.add(nomeEquipe);
        equipe.add(Box.createVerticalStrut(12));

        for (int i = 0; i < jogador.getQuantidadeMonstros(); i++) {
            Monstro monstro = jogador.getMonstro(i);
            JPanel carta = criarCartaMonstro(monstro, jogador, i, equipeAtiva);
            carta.setAlignmentX(Component.LEFT_ALIGNMENT);
            equipe.add(carta);
            equipe.add(Box.createVerticalStrut(12));
        }

        return equipe;
    }

    private JPanel criarCartaMonstro(Monstro monstro, Jogador jogador,
            int indice, boolean equipeAtiva) {
        Color corTipo = corDoTipo(monstro.getTipo());
        boolean selecionado = equipeAtiva && indice == monstroSelecionado;
        JPanel carta = new JPanel(new BorderLayout(10, 7));
        carta.setBackground(monstro.isVivo()
                ? new Color(27, 33, 49) : new Color(23, 26, 36));
        Border borda = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        selecionado ? corTipo : new Color(48, 56, 76),
                        selecionado ? 2 : 1),
                BorderFactory.createEmptyBorder(14, 14, 12, 14));
        carta.setBorder(borda);
        carta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 168));
        carta.setPreferredSize(new Dimension(280, 168));

        JPanel topo = new JPanel(new BorderLayout(8, 0));
        topo.setOpaque(false);
        JLabel icone = new JLabel(simboloDoTipo(monstro.getTipo()), SwingConstants.CENTER);
        icone.setOpaque(true);
        icone.setBackground(corTipo);
        icone.setForeground(Color.WHITE);
        icone.setFont(new Font("Segoe UI Symbol", Font.BOLD, 18));
        icone.setPreferredSize(new Dimension(42, 42));
        JLabel nome = new JLabel(monstro.getNome());
        nome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nome.setForeground(monstro.isVivo() ? Color.WHITE : new Color(120, 126, 140));
        JLabel tipo = new JLabel(monstro.getTipo().toUpperCase()
                + "  •  ATQ " + monstro.getAtaque());
        tipo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        tipo.setForeground(corTipo);
        JPanel dados = new JPanel();
        dados.setOpaque(false);
        dados.setLayout(new BoxLayout(dados, BoxLayout.Y_AXIS));
        dados.add(nome);
        dados.add(Box.createVerticalStrut(4));
        dados.add(tipo);
        topo.add(icone, BorderLayout.WEST);
        topo.add(dados, BorderLayout.CENTER);

        JProgressBar vida = new JProgressBar(0, monstro.getVidaMaxima());
        vida.setValue(monstro.getVida());
        vida.setString(monstro.getVida() + " HP");
        vida.setStringPainted(true);
        vida.setFont(new Font("Segoe UI", Font.BOLD, 10));
        vida.setForeground(monstro.getVida() <= 45
                ? new Color(222, 82, 91) : new Color(71, 190, 132));
        vida.setBackground(new Color(47, 54, 72));
        vida.setBorderPainted(false);
        vida.setPreferredSize(new Dimension(190, 20));
        vida.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JButton selecionar = criarBotao(
                selecionado ? "MONSTRO ATIVO" : "SELECIONAR MONSTRO",
                selecionado ? corTipo : new Color(42, 50, 69));
        selecionar.setFont(new Font("Segoe UI", Font.BOLD, 10));
        selecionar.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        selecionar.setEnabled(equipeAtiva && monstro.isVivo());
        selecionar.addActionListener(e -> {
            monstroSelecionado = indice;
            atualizarInterface();
        });

        JPanel conteudo = new JPanel();
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.add(topo);
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(vida);
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(selecionar);
        carta.add(conteudo, BorderLayout.CENTER);
        return carta;
    }

    private Color corDoTipo(String tipo) {
        switch (tipo) {
            case "Fogo":
                return new Color(235, 107, 67);
            case "Água":
                return new Color(66, 150, 218);
            default:
                return new Color(139, 173, 91);
        }
    }

    private String simboloDoTipo(String tipo) {
        switch (tipo) {
            case "Fogo":
                return "F";
            case "Água":
                return "A";
            default:
                return "T";
        }
    }

    private void atacarIndividualmente() {
        Monstro atacante = obterMonstroSelecionado();
        Jogador defensor = obterDefensor();
        Monstro alvo = selecionarAlvo(defensor);
        if (alvo == null) {
            return;
        }
        int vidaAnterior = alvo.getVida();
        alvo.receberDano(atacante.getAtaque());
        registrar(atacante.getNome() + " atacou " + alvo.getNome()
                + " e causou " + (vidaAnterior - alvo.getVida()) + " de dano.");
        concluirAcao();
    }

    private void atacarEmGrupo() {
        Monstro atacante = obterMonstroSelecionado();
        Jogador defensor = obterDefensor();
        int dano = (int) (atacante.getAtaque() * 0.6);
        registrar(atacante.getNome() + " usou ataque em grupo!");
        for (int i = 0; i < defensor.getQuantidadeMonstros(); i++) {
            Monstro alvo = defensor.getMonstro(i);
            if (alvo.isVivo()) {
                int vidaAnterior = alvo.getVida();
                alvo.receberDano(dano);
                registrar("  " + alvo.getNome() + " recebeu "
                        + (vidaAnterior - alvo.getVida()) + " de dano.");
            }
        }
        concluirAcao();
    }

    private void defenderIndividualmente() {
        Monstro monstro = obterMonstroSelecionado();
        monstro.defenderIndividualmente();
        registrar(monstro.getNome() + " ativou a defesa individual.");
        concluirAcao();
    }

    private void defenderEquipe() {
        Jogador jogador = obterAtacante();
        jogador.defenderEmGrupo();
        registrar(jogador.getNome() + " ativou a defesa em grupo.");
        concluirAcao();
    }

    private Monstro selecionarAlvo(Jogador defensor) {
        Monstro[] vivos = new Monstro[defensor.getQuantidadeMonstros()];
        int quantidadeVivos = 0;
        for (int i = 0; i < defensor.getQuantidadeMonstros(); i++) {
            Monstro monstro = defensor.getMonstro(i);
            if (monstro.isVivo()) {
                vivos[quantidadeVivos++] = monstro;
            }
        }
        Object escolha = JOptionPane.showInputDialog(
                frame,
                "Escolha o monstro que receberá o ataque:",
                "Selecionar alvo",
                JOptionPane.PLAIN_MESSAGE,
                null,
                Arrays.copyOf(vivos, quantidadeVivos),
                vivos[0]);
        if (escolha instanceof Monstro) {
            return (Monstro) escolha;
        }
        return null;
    }

    private Jogador obterAtacante() {
        return turno % 2 == 1 ? jogador1 : jogador2;
    }

    private Jogador obterDefensor() {
        return turno % 2 == 1 ? jogador2 : jogador1;
    }

    private Monstro obterMonstroSelecionado() {
        garantirMonstroSelecionado(obterAtacante());
        return obterAtacante().getMonstro(monstroSelecionado);
    }

    private void garantirMonstroSelecionado(Jogador jogador) {
        if (monstroSelecionado < 0
                || monstroSelecionado >= jogador.getQuantidadeMonstros()
                || !jogador.getMonstro(monstroSelecionado).isVivo()) {
            for (int i = 0; i < jogador.getQuantidadeMonstros(); i++) {
                if (jogador.getMonstro(i).isVivo()) {
                    monstroSelecionado = i;
                    return;
                }
            }
        }
    }

    private void concluirAcao() {
        if (!jogador1.temMonstroVivo() || !jogador2.temMonstroVivo()) {
            atualizarInterface();
            Jogador vencedor = jogador1.temMonstroVivo() ? jogador1 : jogador2;
            JOptionPane.showMessageDialog(
                    frame,
                    vencedor.getNome() + " venceu a batalha!",
                    "Fim de jogo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        turno++;
        monstroSelecionado = -1;
        obterAtacante().resetarDefesas();
        atualizarInterface();
    }

    private void registrar(String mensagem) {
        registro.append(mensagem + "\n");
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    private void reiniciarJogo() {
        novoJogo();
        registro.setText("");
        registrar("A batalha começou! Jogador 1, escolha sua jogada.");
        atualizarInterface();
    }
}
