# Protein alignment and GOR secondary structure prediction

Two bioinformatics tools written in Java, each with a Python CGI web interface:

- **Alignment:** pairwise protein sequence alignment with Gotoh (affine gap costs) or Needleman-Wunsch / Smith-Waterman (linear gap costs), in global, local and freeshift mode.
- **GOR:** secondary structure prediction (helix, sheet, coil) with GOR I, III and IV. It can also predict from multiple alignments, train new models and validate predictions with Q3 and SOV scores.

This was a group project by group 15 of the bioinformatics programming lab (ProPra) at LMU/TUM Munich.

## Contributors

- **Alignment:** Laura Martin, Toan David Huynh Ngoc
- **GOR:** Daniel Bernardi, Lucas Nassonov

## Folders

| Folder | Contents |
|---|---|
| `alignment/src` | Java source for alignment and alignment validation |
| `alignment/web` | cgi and plot scripts |
| `alignment/matrices` | Substitution matrices |
| `alignment/benchmark` | Runtime comparison: dynamic programming and recursion |
| `gor/src` | Java source: `predict`, `train` and `validate` |
| `gor/web` | cgi and supporting scripts |
| `gor/models` | Models trained on CB513 |
| `gor/results` | Result plots |
| `gor/tools` | Script that exports PDB IDs from the course database |

## Requirements

- JDK 17 or newer
- Python 3 for the web pages: `pip install -r requirements.txt`

The built programs are not included. Run `./build.sh` first to create them in `jars/`.

## Command line

### Alignment

```bash
java -jar jars/alignment.jar --pairs pairs.txt --seqlib seqlib.txt \
  -m alignment/matrices/blosum62.mat --mode global --format ali
```

- `pairs.txt` has two IDs per line: `id1 id2`
- `seqlib.txt` has one sequence per line: `id:SEQUENCE`
- `--mode` is `global`, `local` or `freeshift`
- `--format` is `scores`, `ali` or `html`
- `--go` and `--ge` set the gap open and gap extend costs (defaults: -12 and -1)
- `--nw` uses linear gap costs

Validate alignments with `java -jar jars/validateAli.jar -f <file>`.

### GOR

```bash
# Predict (the GOR version is detected from the model)
java -jar jars/predict.jar --model gor/models/gor4_cb513_model.txt \
  --seq input.fasta --format txt > prediction.txt

# Train: --method is gor1, gor3 or gor4
java -jar jars/train.jar --db seclib.txt --method gor3 --model my_model.txt

# Validate
java -jar jars/validateGor.jar -p prediction.txt -r reference.txt -d details.txt -f txt
```

Use `--maf <folder>` instead of `--seq` to predict from multiple alignments, and add `--probabilities` to print probabilities.

Training and reference files look like this:

```
>id
AS MKVLAAGIV
SS CCHHHHHCC
```

## Web pages

The pages are `alignment/web/Alignment_CGI.py` and `gor/web/Test.py`. They need a web server that runs CGI scripts from their own folder and can write to `alignment/web` and `gor/web`.

- **PDB ID search on the alignment page** needs the course's MySQL database. Set its password in the environment variable `BIOPRAKT_DB_PASSWORD`. The database is not included here.
- **The 3D view on the GOR page** needs [JSmol](https://jmol.sourceforge.net/) in `gor/web/jsmol`.

These pages were written for a course. They use fixed file names and don't fully check uploads, so don't put them on a public server as they are.
